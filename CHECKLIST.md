# ✅ Checklist - Agenda Alarm

Use este checklist para garantir que tudo está configurado corretamente.

---

## 🔧 Preparação do Ambiente

### Java/JDK
- [ ] JDK 17 instalado (testar: `java -version`)
- [ ] JAVA_HOME configurado em variáveis de ambiente
- [ ] Reiniciei PowerShell após configurar

### Android SDK
- [ ] Android SDK instalado em `C:\Android\sdk`
- [ ] ANDROID_HOME configurado em variáveis de ambiente
- [ ] `platform-tools` instalado
- [ ] `build-tools;34.0.0` instalado
- [ ] `platforms;android-34` instalado
- [ ] ADB funcionando (testar: `adb --version`)

### Gradle
- [ ] Projeto Gradle criado com estrutura correta
- [ ] `gradlew.bat` presente na raiz
- [ ] `app/build.gradle.kts` configurado

---

## 📱 Código e Arquivos

### Arquivos Kotlin
- [ ] `NotificationListenerService.kt` criado
- [ ] `AgendarAlarmeHelper.kt` criado
- [ ] `MainActivity.kt` criado
- [ ] `AlarmActivity.kt` criado
- [ ] `AlarmReceiver.kt` criado

### Arquivos XML
- [ ] `AndroidManifest.xml` com permissões
- [ ] `activity_main.xml` com 3 botões
- [ ] `activity_alarm.xml` com tela vermelha
- [ ] `strings.xml` com recursos
- [ ] `styles.xml` com tema

### Arquivos de Build
- [ ] `app/build.gradle.kts` com dependências
- [ ] `build.gradle.kts` root configurado
- [ ] `settings.gradle.kts` importa app
- [ ] `gradle.properties` configurado

### Documentação
- [ ] `README.md` criado
- [ ] `COMECE_AQUI.txt` criado
- [ ] `SETUP_SDK.md` criado
- [ ] `ARQUITETURA.md` criado
- [ ] `PROXIMOS_PASSOS.md` criado
- [ ] `RESUMO_PROJETO.txt` criado

---

## 🔨 Compilação

### Antes de Compilar
- [ ] Variáveis de ambiente configuradas (JAVA_HOME, ANDROID_HOME)
- [ ] PowerShell aberto na pasta do projeto
- [ ] Internet disponível (para download de dependências)

### Compilar APK
- [ ] Executei: `.\gradlew.bat assembleDebug`
- [ ] Compilação completou com "BUILD SUCCESSFUL"
- [ ] APK gerado em: `app\build\outputs\apk\debug\app-debug.apk`
- [ ] Tamanho do APK ~5-10 MB

### Verificar APK
- [ ] Arquivo existe: `app\build\outputs\apk\debug\app-debug.apk`
- [ ] Arquivo tem mais de 1 MB
- [ ] Consigo renomear e mover o arquivo

---

## 📲 Instalação no Celular

### Antes de Instalar
- [ ] Samsung A15 está conectado ao PC (USB)
- [ ] Modo de Desenvolvedor ativado no celular
- [ ] Depuração USB ativada
- [ ] `adb devices` mostra meu celular

### Instalar
- [ ] Executei: `adb install -r app\build\outputs\apk\debug\app-debug.apk`
- [ ] Instalação completou com "Success"
- [ ] App aparece na tela do celular
- [ ] Consigo abrir o app

### Verificar Instalação
- [ ] App "Agenda Alarm" está em Aplicativos
- [ ] Consigo abrir o app normalmente
- [ ] Tela principal mostra 3 botões + campo de minutos

---

## ⚙️ Permissões no Celular

### Botão 1: Acesso a Notificações
- [ ] Cliquei no botão "Ativar Acesso a Notificações"
- [ ] Fui para Configurações > Aplicativos Especiais > Acesso a Notificações
- [ ] Encontrei "Agenda Alarm" na lista
- [ ] Ativei a permissão
- [ ] Voltei para o app

### Botão 2: Sobrepor Outros Apps
- [ ] Cliquei no botão "Permitir Sobrepor Outros Apps"
- [ ] Fui para Configurações > Aplicativos > "Agenda Alarm"
- [ ] Cliquei em ⋮ (3 pontinhos)
- [ ] Selecionei "Permitir configurações restritas"
- [ ] Voltei
- [ ] Cliquei novamente no botão do app
- [ ] Ativei a permissão

### Botão 3: Economia de Bateria
- [ ] Cliquei no botão "Desativar Economia de Bateria"
- [ ] Fui para Configurações > Bateria e Dispositivo > Bateria
- [ ] Encontrei "Agenda Alarm" em aplicativos otimizados
- [ ] Cliquei e selecionei "Sem restrições"
- [ ] Voltei para o app

### Configuração de Minutos
- [ ] Campo mostra "9" (ou seu valor)
- [ ] Consigo digitar um número diferente
- [ ] Cliquei em "Salvar Configuração"
- [ ] Mensagem apareceu confirmando

---

## 🧪 Teste Inicial

### Teste com Botão
- [ ] Cliquei em "Testar Alarme"
- [ ] Mensagem apareceu: "Teste iniciado! Alarme em 9 minutos"
- [ ] Aguardei 9 minutos
- [ ] Google Relógio tocou automaticamente
- [ ] Cliquei em "Dispensar" no alarme
- [ ] Alarme desapareceu da lista ✓

### Teste com Notificação Real
- [ ] Fiz login no Google Agenda no celular
- [ ] Criei uma reunião para daqui a 15 minutos
- [ ] Aguardei notificação chegar
- [ ] App silenciosamente criou alarme
- [ ] Alarme tocou na hora correta
- [ ] Cliquei "Dispensar"
- [ ] Alarme desapareceu ✓

---

## 📊 Verificações Técnicas

### Logs
- [ ] Consigo ver logs no Android Studio
- [ ] Logs mostram: "Notificação interceptada"
- [ ] Logs mostram: "Alarme agendado"
- [ ] Sem erros de NullPointerException

### Comportamento
- [ ] App continua rodando em background
- [ ] Notificações chegam mesmo com app fechado
- [ ] Alarmes são criados mesmo com tela apagada
- [ ] App não drena bateria anormalmente

### Integração
- [ ] Google Agenda: notificação chega ✓
- [ ] Agenda Alarm: intercepta ✓
- [ ] Google Relógio: alarme criado ✓
- [ ] Fluxo completo: OK ✓

---

## 🐛 Troubleshooting (Se der erro)

### Se não compilar
- [ ] [ ] Executei: `.\gradlew.bat clean`
- [ ] [ ] Executei: `.\gradlew.bat assembleDebug`
- [ ] [ ] Checagem JAVA_HOME e ANDROID_HOME

### Se não instalar
- [ ] [ ] Desinstalei versão anterior
- [ ] [ ] Executei: `adb uninstall com.exemplo.agendaalarm`
- [ ] [ ] Tentei instalar novamente

### Se permissões não funcionam
- [ ] [ ] Reiniciei o celular
- [ ] [ ] Desinstalei e instalei novamente
- [ ] [ ] Checkai todas 3 permissões novamente

### Se alarme não toca
- [ ] [ ] Google Relógio está instalado
- [ ] [ ] Google Agenda está instalado
- [ ] [ ] Cliquei em "Testar Alarme" (vai funcionar)
- [ ] [ ] Economia de bateria desativada

---

## ✨ Pronto!

Se todos os itens estão marcados: **PARABÉNS! 🎉**

Seu app está 100% funcional!

---

## 📈 Próximas Etapas (Opcional)

- [ ] Customizar cores e tema
- [ ] Adicionar suporte a mais calendários
- [ ] Adicionar som customizado para alarme
- [ ] Criar versão pública para Play Store
- [ ] Adicionar histórico de reuniões
- [ ] Integrar com Google Calendar API

---

**Data de início**: ________________  
**Data de conclusão**: ________________  
**Responsável**: ________________

---

Boa sorte! 🚀
