## About MC-Networking

**MC-Networking** is a Minecraft mod created to simulate real IP networks, devices and protocols within the game.  
This mod was created with a dual goal: to provide an interactive teaching tool to learn networking and to integrate the
potential of IT networks into the mechanics of the game world.

### How does it work

The mod introduces to the base game new blocks that represent the hardware devices, and new items that represent the
network cables used to physically link the devices.

![Network devices and cables](https://raw.githubusercontent.com/Eugenio-Guidetti/MC-Networking/refs/heads/master/screenshots/1.png)

By interacting with a networking device, it is possible to use and configure it thanks to a custom CLI, emulated
within the game interface.

![Traceroute command](https://raw.githubusercontent.com/Eugenio-Guidetti/MC-Networking/refs/heads/master/screenshots/traceroute.png)

### Current Features

The project is still under development. As of now, the following has been implemented:

* **Networking devices:**
    * `Hub`
    * `Switch`
    * `Router`


* **End devices:**
    * `Host`
    * `Server`
    * `RedstoneSensor`
    * `RedstoneActuator`


* **Protocols:**
    * `ARP`
    * `ICMP`
    * `TCP`
    * `UDP`
    * `HTTP 1.0`


* **Main CLI commands:**
    * `hostname`: to set a device's hostname.
    * `interface`: to manage network interfaces (e.g., `eth0`, `lo`).
    * `ip`: to configure the network interfaces' addresses and the default gateways on the hosts.
    * `show`: to inspect configurations, ARP caches and routes.
    * `ping` and `traceroute`: to diagnose your networks.
    * `curl`: to send HTTP requests


* **WebUI:**
    * Interact with the in-game network devices from your browser through a WebUI

![Curl command](https://raw.githubusercontent.com/Eugenio-Guidetti/MC-Networking/refs/heads/master/screenshots/curl.png)

### Download

The mod is available for download on [Modrinth](https://modrinth.com/mod/mc-networking)
and [CurseForge](https://www.curseforge.com/minecraft/mc-mods/mc-networking) or from
the [GitHub repository.](https://github.com/Eugenio-Guidetti/MC-Networking/)

---

## Cos'è MC-Networking

**MC-Networking** è una mod per Minecraft creata per simulare reti IP, apparati e protocolli di rete reali all'interno
del gioco.  
Questa mod nasce con un duplice obiettivo: fornire uno strumento didattico interattivo per l'apprendimento del
networking e integrare le potenzialità delle reti informatiche direttamente nelle meccaniche del mondo di gioco.

### Come funziona

La mod introduce nel gioco base nuovi blocchi, che rappresentano i veri e propri apparati hardware, e nuovi oggetti
(item), che fungono da cavi di rete per collegare fisicamente le macchine tra loro.

![Apparati di rete e cavi](https://raw.githubusercontent.com/Eugenio-Guidetti/MC-Networking/refs/heads/master/screenshots/1.png)

Interagendo con un apparato è possibile utilizzarlo e configurarlo tramite una CLI custom, emulata direttamente
nell'interfaccia di gioco.

![Command traceroute](https://raw.githubusercontent.com/Eugenio-Guidetti/MC-Networking/refs/heads/master/screenshots/traceroute.png)

### Funzionalità Attuali

Il progetto è ancora in fase di sviluppo. Al momento sono stati implementati:

* **Apparati di rete:**
    * `Hub`
    * `Switch`
    * `Router`


* **Dispositivi finali:**
    * `Host`
    * `Server`
    * `RedstoneSensor`
    * `RedstoneActuator`


* **Protocolli:**
    * `ARP`
    * `ICMP`
    * `TCP`
    * `UDP`
    * `HTTP 1.0`


* **Comandi CLI principali:**
    * `hostname`: per impostare il nome del dispositivo.
    * `interface`: per la gestione delle interfacce di rete (es. `eth0`, `lo`).
    * `ip`: per configurare gli indirizzi delle interfacce e i default gateway sugli host.
    * `show`: per ispezionare le configurazioni, la cache ARP e le rotte.
    * `ping` e `traceroute`: per diagnosticare le reti.
    * `curl`: per inviare richieste HTTP


* **WebUI:**
    * Interagisci con gli apparati di rete del gioco dal browser tramite una WebUI

![Comando curl](https://raw.githubusercontent.com/Eugenio-Guidetti/MC-Networking/refs/heads/master/screenshots/curl.png)

### Download

È possibile scaricare la mod su [Modrinth](https://modrinth.com/mod/mc-networking)
e [CurseForge](https://www.curseforge.com/minecraft/mc-mods/mc-networking) o
dalla [repository GitHub.](https://github.com/Eugenio-Guidetti/MC-Networking/)