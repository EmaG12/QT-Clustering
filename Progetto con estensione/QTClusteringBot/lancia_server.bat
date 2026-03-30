@echo off
:: Si sposta nella cartella reale del Server per fargli trovare i file di configurazione
cd /d "../../Progetto/QTServer"

:: Avvia il bat originale del server
call avvia_server.bat