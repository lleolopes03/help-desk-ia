#!/bin/sh
set -e

# Permite subir a partir de um clone limpo sem gravar segredo no repositório.
# O segredo gerado vale só até o container reiniciar: os logins anteriores deixam de valer.
if [ -z "$JWT_SECRET" ]; then
  echo "JWT_SECRET não definido: gerando um segredo temporário."
  JWT_SECRET="$(head -c 48 /dev/urandom | base64 -w 0)"
  export JWT_SECRET
fi

# exec: o Java vira o processo 1 e recebe o sinal de parada do Docker.
exec java -jar app.jar
