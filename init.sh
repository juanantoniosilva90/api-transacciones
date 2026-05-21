#!/bin/bash

# Script de inicialización para API de Transacciones
# Uso: bash init.sh

set -e

echo "╔════════════════════════════════════════╗"
echo "║  API de Transacciones - Inicialización  ║"
echo "╚════════════════════════════════════════╝"
echo ""

# Colores
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Verificar requisitos
echo -e "${BLUE}Verificando requisitos...${NC}"

# Verificar Java
if ! command -v java &> /dev/null; then
    echo -e "${YELLOW}✗ Java no está instalado${NC}"
    echo "  Descargalo desde: https://www.oracle.com/java/technologies/downloads/"
    exit 1
fi
JAVA_VERSION=$(java -version 2>&1 | grep -oE '[0-9]+' | head -1)
echo -e "${GREEN}✓ Java ${JAVA_VERSION} encontrado${NC}"

# Verificar Maven
if ! command -v mvn &> /dev/null; then
    echo -e "${YELLOW}✗ Maven no está instalado${NC}"
    echo "  Descargalo desde: https://maven.apache.org/download.cgi"
    exit 1
fi
echo -e "${GREEN}✓ Maven encontrado${NC}"

# Verificar Node.js
if ! command -v node &> /dev/null; then
    echo -e "${YELLOW}✗ Node.js no está instalado${NC}"
    echo "  Descargalo desde: https://nodejs.org/"
    exit 1
fi
NODE_VERSION=$(node -v)
echo -e "${GREEN}✓ Node.js ${NODE_VERSION} encontrado${NC}"

echo ""
echo -e "${BLUE}Compilando backend...${NC}"
mvn clean package -DskipTests
echo -e "${GREEN}✓ Backend compilado${NC}"

echo ""
echo -e "${BLUE}Instalando dependencias frontend...${NC}"
cd frontend
npm ci
echo -e "${GREEN}✓ Dependencias frontend instaladas${NC}"
cd ..

echo ""
echo "╔════════════════════════════════════════╗"
echo -e "║${GREEN}  ✓ Inicialización completada${NC}       ║"
echo "╚════════════════════════════════════════╝"
echo ""
echo "Próximos pasos:"
echo "  1. Backend:  mvn spring-boot:run"
echo "  2. Frontend: cd frontend && npm run dev"
echo ""
echo "Credenciales de prueba:"
echo "  Usuario: admin"
echo "  Contraseña: admin123"
echo ""
