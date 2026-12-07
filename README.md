# Agenda Alarm - App Android

Aplicativo Android que cria alarmes automaticamente no Google Relógio quando recebe notificações da Google Agenda.

## 🎯 Funcionalidade

- **Detecta notificações** do Google Agenda
- **Cria automaticamente** um alarme no app do Google Relógio
- **Configurável**: Defina quantos minutos antes da reunião o alarme deve tocar (padrão: 9 min)
- **Limpeza automática**: O alarme desaparece da lista após ser dispensado
- **Background**: Funciona mesmo com a tela apagada
- **Sem bateria**: Otimizado para não drenar bateria

## ⚙️ Requisitos

Antes de compilar, você precisa de:

1. **JDK 17+** - Necessário para compilar o projeto
2. **Android SDK** - Para gerar o APK
3. **Gradle** - Gerenciador de dependências (já incluído no projeto)

### Instalação do Ambiente (Windows)

#### 1. Instalar JDK 17

Baixe do site oficial:
- Link: https://www.oracle.com/java/technologies/downloads/#java17
- Ou use: `choco install openjdk17` (se tiver Chocolatey instalado)

Após instalar, configure as variáveis de ambiente:
1. Vá em **Configurações > Sistema > Variáveis de Ambiente**
2. Clique em **Variáveis de Ambiente**
3. Crie uma nova variável de sistema:
   - **Nome**: `JAVA_HOME`
   - **Valor**: `C:\Program Files\Java\jdk-17` (ou o caminho da sua instalação)

#### 2. Instalar Android SDK

**Opção A: Instalar SDK manualmente (Recomendado)**

1. Crie uma pasta para o SDK:
   ```
   C:\Android\sdk
   ```

2. Baixe o Android SDK Command Line Tools:
   - Link: https://developer.android.com/tools/releases/cmdline-tools
   - Descompacte em `C:\Android\sdk\cmdline-tools`

3. Configure as variáveis de ambiente:
   - **Nome**: `ANDROID_HOME`
   - **Valor**: `C:\Android\sdk`

4. Abra PowerShell e execute:
   ```powershell
   $env:ANDROID_HOME = "C:\Android\sdk"
   $env:Path += ";C:\Android\sdk\cmdline-tools\latest\bin"
   
   # Instalar as ferramentas necessárias
   sdkmanager --install "platform-tools" "build-tools;34.0.0" "platforms;android-34"
   ```

**Opção B: Usar Android Studio (mais fácil mas ocupa mais espaço)**
- Baixe em: https://developer.android.com/studio

## 🔧 Compilar o APK

1. Abra PowerShell na pasta do projeto:
   ```powershell
   cd "C:\Users\guilherme.lima_nimbi\App para andorid pessoal\AgendaAlarm"
   ```

2. Configure as variáveis de ambiente (primeira vez):
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
   $env:ANDROID_HOME = "C:\Android\sdk"
   $env:Path += ";$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\build-tools\34.0.0"
   ```

3. Compile o APK:
   ```powershell
   .\gradlew.bat assembleDebug
   ```

4. O arquivo gerado será:
   ```
   app\build\outputs\apk\debug\app-debug.apk
   ```

## 📱 Instalar no Celular

### Pelo cabo USB:
1. Conecte o Samsung A15 ao PC via USB
2. Ative o "Modo de Desenvolvimento" nas configurações
3. Abra PowerShell na pasta do projeto:
   ```powershell
   # Verificar conectividade
   adb devices
   
   # Instalar APK
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```

### Por arquivo:
1. Copie o `app-debug.apk` para o celular (WhatsApp, Drive, etc)
2. Abra o arquivo no celular e instale

## 🚀 Primeira Execução

Após instalar, execute o app e siga os passos:

1. **Clique em "Ativar Acesso a Notificações"**
   - Procure por "Agenda Alarm" na lista
   - Ative a permissão

2. **Clique em "Permitir Sobrepor Outros Apps"**
   - Essa permissão é essencial para funcionar em background no Samsung A15

3. **Clique em "Desativar Economia de Bateria"**
   - Configure o app como "Sem restrições"

4. **Defina o tempo em minutos** (padrão é 9)

5. **Clique em "Testar Alarme"** para verificar se tudo funciona

## 📋 Como Funciona

1. O app fica em background escutando notificações
2. Quando chega uma notificação do Google Agenda:
   - Extrai o título da reunião
   - Calcula a hora do alarme (X minutos depois)
   - Envia um comando para o Google Relógio criar o alarme
3. O alarme toca na hora e desaparece automaticamente após dispensado

## 🛠️ Troubleshooting

**APK não compila:**
- Certifique-se que JAVA_HOME e ANDROID_HOME estão configurados corretamente
- Tente: `.\gradlew.bat clean` e depois `.\gradlew.bat assembleDebug`

**Alarme não funciona:**
- Verifique se o app tem acesso a notificações (passo 1 acima)
- Verifique se a permissão "Sobrepor Outros Apps" está ativa
- Revise a economia de bateria para o app

**Alarme não some da lista:**
- Certifique-se que está usando o Google Relógio (não o Samsung Clock)
- Pressione "Dispensar" corretamente

## 📝 Variáveis Configuráveis

- **Minutos do alarme**: Editável na tela principal (1-120 minutos)
- **Pacote da agenda**: Pode ser alterado no código (padrão: com.google.android.calendar)
- **Google Clock package**: Sempre usa com.google.android.deskclock

## ⚠️ Notas Importantes

- **Sideload**: Como você instala por fora da Play Store, o Android pode bloquear permissões. Se isso acontecer, vá em **Configurações > Apps > Seu App > ⋮ > Permitir configurações restritas**.
- **Bateria**: O app é otimizado para não drenar bateria, mas desative economia de bateria especificamente para ele.
- **Privacidade**: O app é totalmente local, não envia dados para nenhum servidor.

## 📧 Suporte

Se tiver problemas, verifique os logs no Android Studio ou execute:
```powershell
adb logcat | findstr "AgendaAlarm"
```

---

**Versão**: 1.0  
**Android Mínimo**: 8.0 (SDK 26)  
**Kotlin**: 1.9.0
