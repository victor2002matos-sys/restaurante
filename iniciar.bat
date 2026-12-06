@echo off
REM Liga o sistema OHMELETE e abre o navegador quando estiver pronto.
REM Basta dar dois cliques neste arquivo. Para desligar, feche esta janela.
title OHMELETE - servidor
cd /d "%~dp0"

REM Se o sistema ja estiver rodando, so abre o navegador
powershell -NoProfile -Command "try { Invoke-WebRequest -UseBasicParsing -TimeoutSec 3 http://localhost:8081 | Out-Null; exit 0 } catch { exit 1 }"
if %errorlevel%==0 (
    echo O sistema ja esta ligado. Abrindo http://localhost:8081 ...
    start "" http://localhost:8081
    timeout /t 5 >nul
    exit /b
)

REM O sistema guarda os dados no PostgreSQL: confere se ele esta ligado
powershell -NoProfile -Command "try { $c = New-Object Net.Sockets.TcpClient; $c.Connect('localhost', 5432); $c.Close(); exit 0 } catch { exit 1 }"
if not %errorlevel%==0 (
    echo O PostgreSQL nao esta respondendo em localhost:5432.
    echo - Se ainda nao instalou, siga o README: instale o PostgreSQL e rode o criar-banco.bat.
    echo - Se ja instalou, ligue o servico: Win+R, digite services.msc e inicie "postgresql-x64-...".
    echo.
    pause
    exit /b 1
)

if not exist target\uds mkdir target\uds

REM Usa os certificados do Windows (necessario quando antivirus como o Avast inspeciona HTTPS)
set MAVEN_OPTS=-Djavax.net.ssl.trustStoreType=Windows-ROOT

echo Ligando o sistema. Na primeira vez pode levar alguns minutos.
echo O navegador abre sozinho quando estiver pronto. Para desligar, feche esta janela.
echo.

REM Espera o sistema responder e abre o navegador, em paralelo
start "" /b powershell -NoProfile -WindowStyle Hidden -Command "for ($i=0; $i -lt 300; $i++) { try { Invoke-WebRequest -UseBasicParsing -TimeoutSec 2 http://localhost:8081 | Out-Null; Start-Process 'http://localhost:8081'; break } catch { Start-Sleep 2 } }"

call "%~dp0mvnw.cmd" spring-boot:run "-Dspring-boot.run.jvmArguments=-Djdk.net.unixdomain.tmpdir=target/uds"

echo.
echo O sistema parou. Se apareceu algum erro acima, tire um print desta janela.
pause
