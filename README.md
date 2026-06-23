# Gioco Match-3

Videogame sviluppato in Java utilizzando la libreria LibGDX.

## Descrizione

Il progetto consiste nella realizzazione di un videogioco Match-3
dove il giocatore deve scambiare gemme adiacenti per creare combinazioni
di almeno tre elementi uguali.

Il gioco presenta:
- sistema di punteggio
- combo
- gemme speciali
- gravità automatica
- animazione della caduta
- due livelli di difficoltà
- ostacoli nel secondo livello


## Tecnologie utilizzate

- Java
- Maven
- LibGDX


## Architettura

Il progetto segue un'architettura a strati:

MODELLO:
- Cella
- Griglia

CONTROLLO:
- GestoreGioco

VISTA:
- GiocoPrincipale
- AvvioDesktop


## Avvio del gioco

Per eseguire:

1. Aprire il progetto con Maven
2. Eseguire AvvioDesktop

oppure utilizzare il file:

giocomatch3-1.0-SNAPSHOT.jar


## Comandi

- Click su due gemme vicine per scambiarle
- Creare combinazioni di almeno 3 gemme
- Raggiungere il punteggio richiesto per completare il livello


## Autore

Alessandro Piazza