@echo off
echo Compilando ImcServer.java...
javac backend\ImcServer.java -d backend\
if %errorlevel% == 0 (
    echo Compilado com sucesso!
) else (
    echo ERRO na compilacao. Verifique se o Java esta instalado.
)
pause
