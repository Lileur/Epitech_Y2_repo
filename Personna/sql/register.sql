BEGIN;
CREATE SCHEMA IF NOT EXISTS persona;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS persona.users (
 user_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), username text NOT NULL CHECK (username ~ '^[a-zA-Z0-9_-]{3,30}$'),
 email text NOT NULL UNIQUE CHECK (email=lower(email) AND length(email)<=254), email_verified_at timestamptz NOT NULL DEFAULT now(),
 consent_at timestamptz NOT NULL, created_at timestamptz NOT NULL DEFAULT now(), interests text NOT NULL DEFAULT '',
 newsletter_time text, timezone text, frequency text CHECK (frequency IN ('daily','weekly') OR frequency IS NULL), subscribed boolean NOT NULL DEFAULT false
);
CREATE UNIQUE INDEX IF NOT EXISTS users_username_unique ON persona.users(lower(username));

CREATE TABLE IF NOT EXISTS persona.auth_requests (
 email text PRIMARY KEY, username text, purpose text NOT NULL CHECK (purpose IN ('register','login')), request_id uuid NOT NULL UNIQUE,
 code_hash text CHECK (code_hash ~ '^[0-9a-f]{64}$'), expires_at timestamptz NOT NULL, attempts integer NOT NULL DEFAULT 0 CHECK (attempts BETWEEN 0 AND 5),
 requested_at timestamptz NOT NULL, window_start timestamptz NOT NULL, request_count integer NOT NULL CHECK (request_count BETWEEN 1 AND 3),
 consent_at timestamptz, status text NOT NULL CHECK (status IN ('pending','sent','failed','consumed','locked'))
);
CREATE TABLE IF NOT EXISTS persona.sessions (
 token_hash text PRIMARY KEY CHECK(token_hash ~ '^[0-9a-f]{64}$'), user_id uuid NOT NULL REFERENCES persona.users(user_id) ON DELETE CASCADE,
 created_at timestamptz NOT NULL DEFAULT now(), expires_at timestamptz NOT NULL
);
DO $$ BEGIN
 IF EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='persona' AND table_name='sessions' AND column_name='session_token_hash')
 AND NOT EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='persona' AND table_name='sessions' AND column_name='token_hash') THEN
  ALTER TABLE persona.sessions RENAME COLUMN session_token_hash TO token_hash;
 END IF;
END $$;
CREATE INDEX IF NOT EXISTS sessions_user_idx ON persona.sessions(user_id);
CREATE TABLE IF NOT EXISTS persona.newsletters (
 newsletter_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), user_id uuid NOT NULL REFERENCES persona.users(user_id) ON DELETE CASCADE,
 subject text NOT NULL, article_urls jsonb NOT NULL DEFAULT '[]'::jsonb, sent_at timestamptz NOT NULL DEFAULT now(),
 status text NOT NULL CHECK(status IN ('sent','failed')), error_message text
);
CREATE INDEX IF NOT EXISTS newsletters_user_sent_idx ON persona.newsletters(user_id,sent_at DESC);

CREATE OR REPLACE FUNCTION persona.request_auth(p_purpose text,p_username text,p_email text)
RETURNS TABLE(send_email boolean,request_id uuid,verification_code text) LANGUAGE plpgsql SET search_path=pg_catalog,persona,public AS $$
DECLARE
 old persona.auth_requests%ROWTYPE;
 t timestamptz:=clock_timestamp();
 rid uuid:=gen_random_uuid();
 random_bytes bytea:=gen_random_bytes(4);
 code text;
BEGIN
 code:=lpad((
   (get_byte(random_bytes,0)::bigint*16777216
   +get_byte(random_bytes,1)::bigint*65536
   +get_byte(random_bytes,2)::bigint*256
   +get_byte(random_bytes,3)::bigint) % 1000000
 )::text,6,'0');
 p_email:=lower(trim(p_email));
 IF p_purpose NOT IN ('register','login') OR p_email IS NULL OR length(p_email)>254
 OR p_email !~ '^[a-z0-9.!#$%&''*+/=?^_`{|}~-]+@[a-z0-9-]+(\.[a-z0-9-]+)+$'
 OR (p_purpose='register' AND (p_username IS NULL OR p_username !~ '^[a-zA-Z0-9_-]{3,30}$')) THEN RETURN QUERY SELECT false,NULL::uuid,NULL::text; RETURN; END IF;
 IF (p_purpose='register' AND EXISTS(SELECT 1 FROM persona.users u WHERE u.email=p_email))
 OR (p_purpose='login' AND NOT EXISTS(SELECT 1 FROM persona.users u WHERE u.email=p_email)) THEN RETURN QUERY SELECT false,NULL::uuid,NULL::text; RETURN; END IF;
 PERFORM pg_advisory_xact_lock(hashtext(p_email));
 SELECT * INTO old FROM persona.auth_requests r WHERE r.email=p_email FOR UPDATE;
 IF FOUND AND (old.requested_at>t-interval '60 seconds' OR (old.window_start>t-interval '1 hour' AND old.request_count>=3)) THEN
  RETURN QUERY SELECT false,NULL::uuid,NULL::text; RETURN;
 END IF;
 INSERT INTO persona.auth_requests AS r(email,username,purpose,request_id,code_hash,expires_at,attempts,requested_at,window_start,request_count,consent_at,status)
 VALUES(p_email,p_username,p_purpose,rid,encode(digest(code,'sha256'),'hex'),t+interval '10 minutes',0,t,t,1,CASE WHEN p_purpose='register' THEN t END,'pending')
 ON CONFLICT(email) DO UPDATE SET username=EXCLUDED.username,purpose=EXCLUDED.purpose,request_id=EXCLUDED.request_id,code_hash=EXCLUDED.code_hash,
 expires_at=EXCLUDED.expires_at,attempts=0,requested_at=t,consent_at=EXCLUDED.consent_at,status='pending',
 window_start=CASE WHEN r.window_start<=t-interval '1 hour' THEN t ELSE r.window_start END,
 request_count=CASE WHEN r.window_start<=t-interval '1 hour' THEN 1 ELSE r.request_count+1 END;
 RETURN QUERY SELECT true,rid,code;
END $$;

CREATE OR REPLACE FUNCTION persona.auth_delivery(p_request_id uuid,p_sent boolean) RETURNS boolean
LANGUAGE plpgsql SET search_path=pg_catalog,persona AS $$ BEGIN
 UPDATE persona.auth_requests SET status=CASE WHEN p_sent THEN 'sent' ELSE 'failed' END,code_hash=CASE WHEN p_sent THEN code_hash ELSE NULL END
 WHERE request_id=p_request_id AND status='pending'; RETURN FOUND;
END $$;

CREATE OR REPLACE FUNCTION persona.verify_auth(p_email text,p_code text) RETURNS TABLE(result text,user_id uuid)
LANGUAGE plpgsql SET search_path=pg_catalog,persona,public AS $$ DECLARE req persona.auth_requests%ROWTYPE; uid uuid;
BEGIN
 SELECT * INTO req FROM persona.auth_requests r WHERE r.email=lower(trim(p_email)) FOR UPDATE;
 IF NOT FOUND OR req.status<>'sent' OR req.expires_at<=clock_timestamp() OR req.attempts>=5 THEN RETURN QUERY SELECT 'invalid',NULL::uuid; RETURN; END IF;
 IF p_code !~ '^[0-9]{6}$' OR req.code_hash IS DISTINCT FROM encode(digest(p_code,'sha256'),'hex') THEN
  UPDATE persona.auth_requests SET attempts=attempts+1,status=CASE WHEN attempts>=4 THEN 'locked' ELSE status END,
  code_hash=CASE WHEN attempts>=4 THEN NULL ELSE code_hash END WHERE email=req.email;
  RETURN QUERY SELECT 'invalid',NULL::uuid; RETURN;
 END IF;
 IF req.purpose='register' THEN
  INSERT INTO persona.users(username,email,consent_at) VALUES(req.username,req.email,req.consent_at) ON CONFLICT DO NOTHING RETURNING persona.users.user_id INTO uid;
 ELSE SELECT u.user_id INTO uid FROM persona.users u WHERE u.email=req.email; END IF;
 IF uid IS NULL THEN RETURN QUERY SELECT 'invalid',NULL::uuid; RETURN; END IF;
 UPDATE persona.auth_requests SET code_hash=NULL,status='consumed' WHERE email=req.email;
 RETURN QUERY SELECT 'verified',uid;
END $$;

CREATE OR REPLACE FUNCTION persona.create_session(p_user_id uuid) RETURNS text
LANGUAGE plpgsql SET search_path=pg_catalog,persona,public AS $$
DECLARE token text:=encode(gen_random_bytes(32),'hex');
BEGIN
 DELETE FROM persona.sessions WHERE expires_at<=clock_timestamp();
 INSERT INTO persona.sessions(token_hash,user_id,expires_at) VALUES(encode(digest(token,'sha256'),'hex'),p_user_id,clock_timestamp()+interval '24 hours');
 RETURN token;
END $$;

CREATE OR REPLACE FUNCTION persona.session_user(p_token text) RETURNS TABLE(user_id uuid,token_hash text)
LANGUAGE sql STABLE SET search_path=pg_catalog,persona,public AS $$
 SELECT s.user_id,s.token_hash FROM persona.sessions s
 WHERE p_token ~ '^[0-9a-f]{64}$' AND s.token_hash=encode(digest(p_token,'sha256'),'hex') AND s.expires_at>clock_timestamp() LIMIT 1
$$;

INSERT INTO persona.users(username,email,consent_at,interests,newsletter_time,timezone,frequency,subscribed)
VALUES('test_persona','persona.test@example.com',now(),'technology, science','09:00','Europe/Paris','daily',false)
ON CONFLICT(email) DO NOTHING;
COMMIT;
