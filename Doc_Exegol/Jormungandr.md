# Jormungandr

## Informations

- **Challenge :** Jormungandr
- **Catégorie :** Reverse
- **Difficulté :** Medium
- **IP cible :** `10.10.0.41`
- **Objectif :** Trouver `user.txt`

---

# 1. Reconnaissance

Le challenge indique :

> Beware of the mischevious snake and pledge your loyalty to Odin!

> Here we search for the "user.txt"

J'ai commencé par effectuer une reconnaissance de la machine afin d'identifier les ports ouverts ainsi que les services disponibles.

## 1.1 Scan Nmap

### Commande

```bash
nmap -sC -sV 10.10.0.41
Résultat
Starting Nmap 7.93 ( https://nmap.org ) at 2026-09-14 16:48 CEST
Nmap scan report for 10.10.0.41
Host is up (0.0093s latency).

PORT   STATE SERVICE VERSION
21/tcp open  ftp     vsftpd 3.0.5
| ftp-anon:
|   Anonymous FTP login allowed (FTP code 230)
|   -rw-r--r--    1 0 0 5409 ... .yggdrasil.cache
|   -rw-r--r--    1 0 0  124 ... poem.txt
|_  ...
22/tcp open  ssh     OpenSSH 10.0p2 Debian 7+deb13u4

Service Info: OS: Unix

Deux services sont particulièrement intéressants :

21/tcp : FTP avec accès anonyme
22/tcp : SSH

Le scan révèle également deux fichiers accessibles via FTP :

.yggdrasil.cache
poem.txt
Techniques utilisées
Network enumeration
Port scanning
Service enumeration
Anonymous FTP enumeration
Outil utilisé
Nmap
2. Énumération FTP

Le scan Nmap indique que l'accès FTP anonyme est autorisé.

Je me suis donc connecté au serveur FTP.

2.1 Connexion FTP
Commande
ftp 10.10.0.41

La connexion anonyme a réussi.

J'ai ensuite effectué une énumération des fichiers présents sur le serveur FTP.

Résultat
drwxr-xr-x    1 0 0 4096 ...
drwxr-xr-x    1 0 0 4096 ...
-rw-r--r--    1 0 0 5409 ... .yggdrasil.cache
-rw-r--r--    1 0 0 124  ... poem.txt

Les deux fichiers intéressants ont été récupérés localement pour analyse :

.yggdrasil.cache
poem.txt
Techniques utilisées
Anonymous FTP
File enumeration
Information disclosure
Outil utilisé
FTP
3. Analyse de poem.txt

Le fichier poem.txt contient :

Handar em ek vanr,
en þú hróðrsvitnis,
böl er beggja þrá;
ulfgi hefir ok vel,
er í böndum skal
bíða ragnarökrs.

Le contenu semble être lié à la thématique nordique du challenge.

Cependant, aucune information directement exploitable n'a été extraite de ce fichier.

J'ai donc poursuivi l'analyse avec .yggdrasil.cache.

4. Analyse de .yggdrasil.cache
4.1 Identification du fichier
Commande
file .yggdrasil.cache
Résultat
.yggdrasil.cache: ASCII text, with very long lines (5408)

Le fichier est donc un fichier texte ASCII contenant une très longue séquence.

L'analyse de son contenu montre une longue suite de caractères 0 et 1.

5. Décodage des données binaires

La présence d'une longue séquence de 0 et 1 laisse penser que les données sont représentées sous forme binaire.

J'ai converti chaque groupe de 8 bits en un octet.

Commande
python3 -c 's=open(".yggdrasil.cache").read().strip(); print(len(s)); open("/tmp/decoded","wb").write(bytes(int(s[i:i+8],2) for i in range(0,len(s),8)))'
Résultat
5408

Un nouveau fichier /tmp/decoded a donc été créé.

6. Analyse des données décodées

J'ai ensuite examiné le début du fichier décodé avec xxd.

Commande
xxd /tmp/decoded
Résultat
00000000: 8004 9599 0200 0000 0000 005d 9428 8c09
00000010: 7373 685f 7061 7373 3094 8c01 4994 8694
...

La présence de la signature :

8004

ainsi que la structure des données indiquent une sérialisation Python de type pickle.

7. Analyse du pickle

J'ai utilisé les outils Python permettant d'analyser la structure du pickle.

L'analyse a révélé une liste contenant plusieurs couples clé/valeur.

Parmi les clés présentes se trouvent :

ssh_pass0
ssh_pass1
ssh_pass2
ssh_pass3
ssh_pass4
...
ssh_pass31

ainsi que :

ssh_user0
ssh_user1
ssh_user2
ssh_user3
ssh_user4
ssh_user5

Chaque valeur correspond à un caractère.

8. Reconstruction des identifiants SSH

Les valeurs associées aux clés ssh_user permettent de reconstruire le nom d'utilisateur :

ssh_user0 = f
ssh_user1 = e
ssh_user2 = n
ssh_user3 = r
ssh_user4 = i
ssh_user5 = r

Ce qui donne :

fenrir

Les valeurs associées aux clés ssh_pass donnent :

ssh_pass0  = I
ssh_pass1  = _
ssh_pass2  = w
ssh_pass3  = i
ssh_pass4  = l
ssh_pass5  = l
ssh_pass6  = _
ssh_pass7  = k
ssh_pass8  = i
ssh_pass9  = l
ssh_pass10 = l
ssh_pass11 = _
ssh_pass12 = o
ssh_pass13 = d
ssh_pass14 = i
ssh_pass15 = n
ssh_pass16 = _
ssh_pass17 = d
ssh_pass18 = u
ssh_pass19 = r
ssh_pass20 = i
ssh_pass21 = n
ssh_pass22 = g
ssh_pass23 = _
ssh_pass24 = r
ssh_pass25 = a
ssh_pass26 = g
ssh_pass27 = n
ssh_pass28 = a
ssh_pass29 = r
ssh_pass30 = o
ssh_pass31 = k

Le mot de passe reconstruit est donc :

I_will_kill_odin_during_ragnarok

Les identifiants SSH obtenus sont :

Username: fenrir
Password: I_will_kill_odin_during_ragnarok
9. Connexion SSH

J'ai utilisé les identifiants précédemment récupérés pour me connecter au service SSH.

Commande
ssh fenrir@10.10.0.41
Mot de passe
I_will_kill_odin_during_ragnarok

La connexion SSH a réussi.

Le shell obtenu était :

fenrir@midgard:~$
10. Énumération du compte fenrir

Une fois connecté en SSH, j'ai effectué une énumération du répertoire personnel.

Commande
ls -la
Résultat
total 32
drwx------ 1 fenrir fenrir 4096 ...
drwxr-xr-x 1 root   root   4096 ...
...
-rw-r--r-- 1 fenrir fenrir 2386 Jul 23 13:42 mjollnir.pyc

Le fichier le plus intéressant est :

mjollnir.pyc

Il s'agit d'un fichier Python compilé.

11. Analyse de mjollnir.pyc avec strings

J'ai commencé par effectuer une analyse rapide avec strings.

Commande
strings mjollnir.pyc
Extraits intéressants
bytes_to_long
long_to_bytes
Service
Username:
Password:
receive
strip
print
username
password
self
username_input
password_input
Wrong credentials!
Successfully logged in!
shell
stdout
stderr
send
subprocess
Popen
loggedin
command
handle
request
sendall
string
newline
Starting server...
0.0.0.0
Server started on
allow_reuse_address
threading
Thread
serve_forever
daemon
start
server_address
sleep
port
host
service
server
server_thread
main
Crypto.Util.number
socketserver
readline
time
getpass
BaseRequestHandler
ThreadingMixIn
TCPServer
DatagramRequestHandler

Ces chaînes indiquent notamment que le programme :

demande un nom d'utilisateur ;
demande un mot de passe ;
vérifie les identifiants ;
reçoit une commande ;
utilise subprocess.Popen pour exécuter cette commande ;
renvoie la sortie au client.
12. Analyse du format Python

Le fichier mjollnir.pyc n'utilisait pas la même version de Python que celle disponible sur la machine cible.

Sur la cible, Python était en version :

Python 3.13.5

J'ai essayé d'utiliser directement le module dis.

Commande
python3 -m dis mjollnir.pyc
Résultat
SyntaxError: source code string cannot contain null bytes

J'ai également essayé de charger manuellement les données marshal.

Résultat
ValueError: bad marshal data (unknown type code)

Cela indiquait que la version de Python utilisée pour compiler le fichier était différente de celle utilisée pour l'analyse.

13. Analyse du header du fichier .pyc

J'ai affiché les premiers octets du fichier.

Commande
python3 -c 'd=open("mjollnir.pyc","rb").read(); print(d[:16].hex())'
Résultat
550d0d0a00000000e516e861b1080000

J'ai ensuite affiché les 64 premiers octets.

Commande
python3 - <<'PY'
import struct

d = open("mjollnir.pyc","rb").read()

magic = d[:4]
print("Magic:", magic.hex())
print("Taille:", len(d))

for i in range(0, min(64, len(d)), 16):
    print(f"{i:04x}: {d[i:i+16].hex(' ')}")
PY
Résultat
Magic: 550d0d0a
Taille: 2386
0000: 55 0d 0d 0a 00 00 00 00 e5 16 e8 61 b1 08 00 00
0010: e3 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00
0020: 00 06 00 00 00 40 00 00 00 73 b6 00 00 00 64 00
0030: 64 01 6c 00 6d 01 5a 01 6d 02 5a 02 01 00 64 00

Le magic number est donc :

550d0d0a

La version Python 3.11 présente sur ma machine utilise quant à elle :

a70d0d0a

Il était donc nécessaire d'utiliser un outil de décompilation compatible avec le bytecode du fichier.

14. Récupération de mjollnir.pyc sur la machine d'analyse

J'ai quitté la session SSH puis récupéré le fichier .pyc avec scp.

Commande
scp fenrir@10.10.0.41:/home/fenrir/mjollnir.pyc .
Résultat
mjollnir.pyc 100% 2386 37.8KB/s   00:00

Le fichier était alors disponible localement :

-rw-r----- 1 root root 2.4K Sep 14 17:00 mjollnir.pyc
15. Identification de l'outil de décompilation

J'ai vérifié les outils de décompilation disponibles.

Commande
command -v pycdc
command -v uncompyle6
command -v decompyle3
Résultat
/opt/tools/bin/pycdc

pycdc était donc disponible.

16. Vérification de la version Python locale
Commande
python3 - <<'PY'
import importlib.util
print("Python actuel :", importlib.util.MAGIC_NUMBER.hex())
print("mjollnir     : 550d0d0a")
PY
Résultat
Python actuel : a70d0d0a
mjollnir     : 550d0d0a

La version Python locale n'utilisait donc pas le même format de bytecode.

17. Décompilation avec pycdc

J'ai utilisé pycdc afin de récupérer le code source du fichier compilé.

Commande
/opt/tools/bin/pycdc mjollnir.pyc
Résultat

Le fichier est identifié comme :

# Source Generated with Decompyle++
# File: mjollnir.pyc (Python 3.8)

Le code décompilé contient :

from Crypto.Util.number import bytes_to_long, long_to_bytes
import sys
import textwrap
import socketserver
import string
import readline
import threading
from time import *
import getpass
import os
import subprocess

Les identifiants du service sont définis par :

username = long_to_bytes(0x6A6F726D756E67616E6472)
password = long_to_bytes(0x4A61675F61725F4A6F726D756E67616E64725F6D696467617264736F726D656E)
18. Décodage des identifiants du service

La valeur :

0x6A6F726D756E67616E6472

correspond à :

jormungandr

La valeur :

0x4A61675F61725F4A6F726D756E67616E64725F6D696467617264736F726D656E

correspond à :

Jag_ar_Jormungandr_midgardsormen

Les identifiants du service sont donc :

Username: jormungandr
Password: Jag_ar_Jormungandr_midgardsormen
19. Analyse du service

Le code décompilé montre que le service écoute sur :

port = 7432
host = '0.0.0.0'

Le programme demande d'abord :

Username:
Password:

Puis vérifie les identifiants :

if username_input == username and password_input == password:
    return True

Après authentification, le programme reçoit une commande :

command = self.receive(b'C:\\User\\Jormungandr> ')

Cette commande est ensuite exécutée avec :

p = subprocess.Popen(
    command,
    shell=True,
    stdout=subprocess.PIPE,
    stderr=subprocess.PIPE
)

Le résultat de la commande est finalement renvoyé au client.

Cette fonctionnalité permet donc l'exécution de commandes à distance après authentification.

20. Énumération du port 7432

J'ai vérifié que le port 7432 était accessible.

Commande
nmap -p 7432 10.10.0.41
Résultat
Starting Nmap 7.93 ( https://nmap.org ) at 2026-09-14 17:08 CEST
Nmap scan report for 10.10.0.41
Host is up (0.0093s latency).

PORT     STATE SERVICE
7432/tcp open  unknown

Nmap done: 1 IP address (1 host up) scanned in -1.43 seconds

Le port 7432/tcp est donc ouvert.

21. Connexion au service avec Netcat

J'ai utilisé Netcat pour me connecter au service.

Commande
nc 10.10.0.41 7432

Le serveur demande :

Username:

J'ai fourni :

jormungandr

Puis :

Password:

J'ai fourni :

Jag_ar_Jormungandr_midgardsormen

Le serveur répond :

Successfully logged in!
C:\User\Jormungandr>

L'authentification est donc réussie.

22. Exécution de commandes à distance

J'ai commencé par vérifier l'utilisateur courant.

Commande
whoami
Résultat
jormungandr

Le service permet donc bien d'exécuter des commandes sur la cible.

23. Énumération du système

J'ai ensuite exécuté :

Commande
ls -la
Résultat
total 76
drwxr-xr-x    1 root root 4096 Sep 14 14:46 .
drwxr-xr-x    1 root root 4096 Sep 14 14:46 ..
-rwxr-xr-x    1 root root    0 Sep 14 14:46 .dockerenv
lrwxrwxrwx    1 root root    7 Jul  4 09:05 bin -> usr/bin
drwxr-xr-x    2 root root 4096 Jul  4 09:05 boot
drwxr-xr-x    5 root root  340 Sep 14 14:46 dev
drwxr-xr-x    1 root root 4096 Aug 27 09:41 etc
drwxr-xr-x    5 root root 4096 Aug 27 09:41 home
lrwxrwxrwx    1 root root    7 Jul  4 09:05 lib -> usr/lib
lrwxrwxrwx    1 root root    9 Jul  4 09:05 lib64 -> usr/lib64
drwxr-xr-x    2 root root 4096 Aug 24 00:00 media
drwxr-xr-x    2 root root 4096 Aug 24 00:00 mnt
drwxr-xr-x    1 root root 4096 Aug 27 09:41 opt
dr-xr-xr-x 1497 root root    0 Sep 14 14:46 proc
drwx------    1 root root 4096 Aug 27 09:41 root
drwxr-xr-x    1 root root 4096 Aug 27 09:41 run
lrwxrwxrwx    1 root root    8 Jul  4 09:05 sbin -> usr/sbin
drwxr-xr-x   13 root root 4096 Jul 31 11:44 sys
drwxrwxrwt    1 root root 4096 Aug 27 09:41 tmp
drwxr-xr-x    1 root root 4096 Aug 24 00:00 usr
drwxr-xr-x    1 root root 4096 Aug 24 00:00 var

La présence de :

.dockerenv

indique que l'environnement est un conteneur Docker.

24. Recherche de user.txt

L'objectif du challenge étant de trouver user.txt, j'ai effectué une recherche récursive dans le système de fichiers.

Commande
find / -name user.txt -type f 2>/dev/null
Résultat
/home/jormungandr/user.txt

Le fichier recherché se trouve donc à :

/home/jormungandr/user.txt
25. Récupération du flag

Le contenu du fichier peut être récupéré avec :

cat /home/jormungandr/user.txt
Flag
[INSÉRER ICI LE CONTENU RÉEL DE user.txt]
26. Chaîne d'exploitation

L'exploitation complète peut être résumée ainsi :

Nmap
    |
    v
FTP anonyme
    |
    v
.yggdrasil.cache
    |
    v
Décodage des données binaires
    |
    v
Extraction des identifiants SSH
    |
    v
SSH -> fenrir
    |
    v
Énumération du répertoire personnel
    |
    v
mjollnir.pyc
    |
    v
Reverse engineering
    |
    v
Décompilation avec pycdc
    |
    v
Extraction des identifiants du service
    |
    v
Port 7432
    |
    v
Netcat
    |
    v
Authentification
    |
    v
Exécution de commandes à distance
    |
    v
Recherche de user.txt
    |
    v
/home/jormungandr/user.txt
27. Techniques utilisées
Technique	Description
Network enumeration	Identification des services accessibles
Port scanning	Recherche des ports ouverts avec Nmap
Service enumeration	Identification des versions des services
Anonymous FTP	Connexion au FTP sans authentification
File enumeration	Recherche de fichiers intéressants
Information disclosure	Récupération d'informations sensibles via FTP
Data decoding	Conversion d'une représentation binaire en données
Credential extraction	Reconstruction des identifiants SSH
SSH authentication	Connexion avec les identifiants récupérés
File enumeration	Recherche de fichiers dans le compte fenrir
Reverse engineering	Analyse de mjollnir.pyc
Python bytecode decompilation	Décompilation du fichier .pyc
Credential extraction	Récupération des identifiants du service
Network enumeration	Vérification du port 7432
Remote command execution	Exécution de commandes via le service
File search	Recherche de user.txt
28. Outils utilisés
Nmap : reconnaissance réseau et énumération des services
FTP : accès au serveur FTP anonyme
Python 3 : décodage et analyse des données
pickletools : analyse de la structure pickle
SSH : connexion à la machine
SCP : récupération de mjollnir.pyc
strings : analyse rapide du bytecode
xxd : analyse hexadécimale
pycdc : décompilation du bytecode Python
Netcat : connexion au service sur le port 7432
whoami : identification de l'utilisateur courant
ls : énumération des fichiers
find : recherche de user.txt
cat : lecture du flag
29. Vulnérabilités et mauvaises configurations identifiées
FTP anonyme

Le serveur FTP autorise une connexion anonyme.

Cette configuration permet à un utilisateur non authentifié d'accéder à des fichiers présents sur le serveur.

Exposition d'informations sensibles

Le fichier .yggdrasil.cache contient des informations permettant de reconstruire des identifiants SSH.

Identifiants récupérables dans un fichier compilé

Le fichier mjollnir.pyc contient les identifiants du service sous une forme qui peut être récupérée par rétro-ingénierie.

Les identifiants ne sont donc pas réellement protégés par le fait qu'ils se trouvent dans un fichier compilé.

Service d'exécution de commandes

Le service accessible sur le port 7432 exécute directement la commande fournie par l'utilisateur avec :

subprocess.Popen(command, shell=True, ...)

Après authentification, cela permet d'exécuter des commandes arbitraires sur la machine.

30. Conclusion

La résolution de Jormungandr repose sur plusieurs étapes successives d'énumération, d'analyse de fichiers et de rétro-ingénierie.

La première étape consiste à identifier les services exposés avec Nmap.

L'accès FTP anonyme permet ensuite de récupérer .yggdrasil.cache. Après décodage et analyse de sa structure, des identifiants SSH sont reconstruits :

fenrir
I_will_kill_odin_during_ragnarok

Ces identifiants permettent d'obtenir un accès SSH à la machine.

L'énumération du compte fenrir révèle ensuite mjollnir.pyc. L'analyse de ce fichier avec strings, puis sa décompilation avec pycdc, permet de récupérer les identifiants du service présent sur le port 7432 :

jormungandr
Jag_ar_Jormungandr_midgardsormen

La connexion à ce service avec Netcat permet d'exécuter des commandes à distance.

Enfin, la commande :

find / -name user.txt -type f 2>/dev/null

permet de localiser le fichier :

/home/jormungandr/user.txt

Le fichier peut ensuite être lu avec :

cat /home/jormungandr/user.txt

Le challenge est ainsi résolu.

```text
[EPI{k0mi0_a0_5kUlDAD09Um}]

par le résultat de cat /home/jormungandr/user.txt.