# Guia de Setup - Android SDK + JDK 17

Este guia vai te ensinar a instalar o Android SDK e JDK 17 no Windows passo a passo.

## Passo 1: Instalar JDK 17

### Opção A: Download manual
1. Acesse: https://www.oracle.com/java/technologies/downloads/#java17
2. Clique em "Windows x64 Installer"
3. Aceite os termos e faça download
4. Execute o instalador
5. Escolha o caminho padrão (normalmente `C:\Program Files\Java\jdk-17`)

### Opção B: Usar Chocolatey (mais rápido)
1. Abra PowerShell como **Administrador**
2. Execute:
   ```powershell
   choco install openjdk17
   ```

### Verificar instalação
Abra PowerShell e execute:
```powershell
java -version
```

Deve aparecer algo como:
```
java version "17.0.X"
```

## Passo 2: Configurar variáveis de ambiente

### Adicionar JAVA_HOME

1. Pressione `Win + X` e clique em **Configurações**
2. Vá em **Sistema > Sobre > Configurações avançadas do sistema**
3. Clique em **Variáveis de Ambiente** (botão no canto inferior direito)
4. Em **Variáveis de Sistema**, clique em **Novo**
5. Preencha:
   - **Nome da variável**: `JAVA_HOME`
   - **Valor da variável**: `C:\Program Files\Java\jdk-17` (ou seu caminho)
6. Clique OK

### Adicionar ANDROID_HOME

1. Crie uma pasta em `C:\Android\sdk`
2. Clique em **Novo** novamente
3. Preencha:
   - **Nome da variável**: `ANDROID_HOME`
   - **Valor da variável**: `C:\Android\sdk`
4. Clique OK

### Adicionar ao PATH

1. Na lista de **Variáveis de Sistema**, clique em `Path` e depois **Editar**
2. Clique em **Novo** e adicione: `C:\Android\sdk\platform-tools`
3. Clique em **Novo** novamente e adicione: `C:\Android\sdk\cmdline-tools\latest\bin`
4. Clique OK em tudo

## Passo 3: Instalar Android SDK

### Download do Android SDK

1. Acesse: https://developer.android.com/tools/releases/cmdline-tools
2. Baixe "Command line tools only" (Windows)
3. Descompacte a pasta `cmdline-tools`
4. Dentro de `C:\Android\sdk`, crie uma pasta chamada `cmdline-tools`
5. Mova a pasta descompactada para dentro dela
6. **Renomeie** a pasta para `latest`

Resultado esperado:
```
C:\Android\sdk\
├── cmdline-tools/
│   └── latest/
│       ├── bin/
│       ├── lib/
│       └── ...
```

### Instalar ferramentas necessárias

1. Abra PowerShell como **Administrador**
2. Execute:

```powershell
$env:ANDROID_HOME = "C:\Android\sdk"

# Instalar platform-tools, build-tools e SDK 34
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat" --install "platform-tools" "build-tools;34.0.0" "platforms;android-34" "ndk;26.0.10792818"
```

3. Pressione `y` para aceitar as licenças

**Isso vai levar uns 5-10 minutos.** Paciência!

## Passo 4: Verificar instalação

Abra PowerShell e execute:

```powershell
# Testando JDK
java -version

# Testando Android SDK
$env:ANDROID_HOME = "C:\Android\sdk"
& "$env:ANDROID_HOME\platform-tools\adb.exe" --version
```

Deve aparecer algo como:
```
Android Debug Bridge version X.X.X
```

## Passo 5: Compilar o projeto

1. Abra PowerShell na pasta do projeto:
```powershell
cd "C:\Users\guilherme.lima_nimbi\App para andorid pessoal\AgendaAlarm"
```

2. Configure as variáveis de ambiente (você pode copiar e colar isso):
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
$env:ANDROID_HOME = "C:\Android\sdk"
```

3. Compile:
```powershell
.\gradlew.bat assembleDebug
```

4. Espere a compilação terminar (5-10 minutos)

5. Se tudo der certo, você verá:
```
BUILD SUCCESSFUL in XXXs
```

O APK estará em:
```
app\build\outputs\apk\debug\app-debug.apk
```

## 🎉 Pronto!

Agora você pode instalar no celular:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## ⚠️ Se der erro...

**"JAVA_HOME not defined"**
- Feche e abra PowerShell novamente para as variáveis atualizarem
- Ou reinicie o computador

**"sdk.dir not defined"**
- Certifique-se que ANDROID_HOME está configurado corretamente
- Tente: `echo $env:ANDROID_HOME` no PowerShell

**"command not found: adb"**
- Adicione novamente `C:\Android\sdk\platform-tools` ao PATH
- Reinicie PowerShell

**A compilação ainda falha**
- Tente: `.\gradlew.bat clean`
- Depois: `.\gradlew.bat assembleDebug`

---

Se tiver dúvidas, consulte:
- Android Studio Setup: https://developer.android.com/studio/install
- JDK Download: https://www.oracle.com/java/technologies/downloads/
