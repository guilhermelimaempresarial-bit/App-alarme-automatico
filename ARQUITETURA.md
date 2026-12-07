# Arquitetura do Agenda Alarm

## 📊 Visão Geral

O app funciona através de um **listener de notificações** que intercepta alertas do Google Agenda e dispara alarmes no Google Relógio.

```
┌─────────────────────────────────────────────────────────────────────┐
│                     FLUXO DE FUNCIONAMENTO                          │
└─────────────────────────────────────────────────────────────────────┘

Google Agenda                    Seu App Android
    │                                 │
    ├─► Notificação de Reunião ──────► NotificationListenerService
    │                                 │
    │                                 ├─► Lê título da reunião
    │                                 ├─► Calcula: agora + 9 minutos
    │                                 ├─► Pega minutos de SharedPreferences
    │                                 │
    │                                 └─► AgendarAlarmeHelper
    │                                     │
    │                                     └─► Intent(ACTION_SET_ALARM)
    │                                         ├─ EXTRA_HOUR
    │                                         ├─ EXTRA_MINUTES
    │                                         ├─ EXTRA_MESSAGE (título)
    │                                         └─ EXTRA_SKIP_UI = true
    │
    │                             Google Relógio
    └────────────────────────────► Cria alarme
                                   │
                                   ├─► Na hora certa: toca
                                   │
                                   └─► Dispensado: some da lista
```

---

## 🔧 Componentes Principais

### 1. **NotificationListenerService** ✅
   - **Arquivo**: `NotificationListenerService.kt`
   - **Responsabilidade**: Escuta todas as notificações do celular
   - **Função**: Filtra notificações do `com.google.android.calendar`
   - **O que faz**:
     1. Recebe evento `onNotificationPosted`
     2. Verifica se é do Google Agenda
     3. Extrai título (`android.title`) e texto da notificação
     4. Chama `AgendarAlarmeHelper.agendarNoGoogleClock()`

### 2. **AgendarAlarmeHelper** ✅
   - **Arquivo**: `AgendarAlarmeHelper.kt`
   - **Responsabilidade**: Cria a Intent para o Google Relógio
   - **Função**: Monta os parâmetros do alarme
   - **O que faz**:
     1. Converte timestamp para hora e minuto
     2. Cria uma `Intent(AlarmClock.ACTION_SET_ALARM)`
     3. Define `setPackage("com.google.android.deskclock")` (essencial!)
     4. Passa: hora, minuto, mensagem (título), `EXTRA_SKIP_UI=true`
     5. Dispara com `context.startActivity()`

### 3. **MainActivity** ✅
   - **Arquivo**: `MainActivity.kt`
   - **Responsabilidade**: Tela principal e configurações
   - **Funções**:
     - Botão: Abrir "Acesso a Notificações" do Android
     - Botão: Abrir "Sobrepor Outros Apps" (essencial para Samsung A15)
     - Botão: Abrir "Ignorar Otimização de Bateria"
     - Campo: Configurar minutos do alarme (1-120)
     - Botão: Testar criando um alarme de verdade
     - Carrega/salva configurações em `SharedPreferences`

### 4. **AlarmActivity** ✅
   - **Arquivo**: `AlarmActivity.kt`
   - **Responsabilidade**: Tela exibida quando o alarme toca
   - **Função**: Mostrar uma tela vermelha com botão "Dispensar"
   - **Nota**: Na verdade, o Google Relógio já toca o alarme e cuida da UI
     - Este arquivo é suporte para expandir funcionalidades no futuro

### 5. **AlarmReceiver** ✅
   - **Arquivo**: `AlarmReceiver.kt`
   - **Responsabilidade**: Receiver para eventos de alarme
   - **Função**: Pode ser usado para tratamento futuro de alarmes
   - **Status**: Suporte para expansão futura

---

## 📄 Arquivos de Configuração

### **AndroidManifest.xml**
Define:
- **Permissões necessárias**:
  - `BIND_NOTIFICATION_LISTENER_SERVICE`: Escutar notificações
  - `SCHEDULE_EXACT_ALARM`: Agendar alarmes
  - `USE_FULL_SCREEN_INTENT`: Alarme em tela cheia
  - `SYSTEM_ALERT_WINDOW`: Sobrepor outros apps (Samsung A15)
  - `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`: Desabilitar economia

- **Services**:
  - `NotificationListenerService`: Declarado com `BIND_NOTIFICATION_LISTENER_SERVICE`

- **Activities**:
  - `MainActivity`: Tela principal
  - `AlarmActivity`: Tela do alarme

### **build.gradle.kts**
- Versão SDK: **34** (Android 14)
- Mínimo SDK: **26** (Android 8.0)
- Kotlin: **1.9.0**
- Dependências: androidx.appcompat, material, constraintlayout

### **gradle.properties**
- Configurações do Gradle

---

## 🔐 Fluxo de Permissões (Android)

```
Instalação do APP
    ↓
Usuário abre MainActivity
    ↓
Clica "Ativar Acesso a Notificações"
    ├─► Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    └─► Sistema Android: busca com.google.android.calendar
        └─► NotificationListenerService recebe eventos
    ↓
Clica "Permitir Sobrepor Outros Apps"
    ├─► Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
    └─► Essencial para disparar alarmes em background no Samsung A15
    ↓
Clica "Desativar Economia de Bateria"
    ├─► Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
    └─► Samsung não mata o app em background
    ↓
Configuração salva em SharedPreferences
    ├─► Chave: "minutos_alarme"
    └─► Valor: 1-120 minutos
```

---

## 📲 Dados Armazenados

**SharedPreferences** (`agendaalarm_config`):
```
{
  "minutos_alarme": 9  // Configurável de 1 a 120
}
```

Nada é enviado para servidores. Tudo é local.

---

## 🔄 Fluxo de Dados Completo

### 1️⃣ **Notificação Chega**
```kotlin
onNotificationPosted(sbn: StatusBarNotification)
    ├─ packageName == "com.google.android.calendar"
    ├─ Extrai: titulo = sbn.notification.extras.getString("android.title")
    └─ Extrai: texto = sbn.notification.extras.getString("android.text")
```

### 2️⃣ **Calcula Horário**
```kotlin
val minutos = sharedPref.getInt("minutos_alarme", 9)
val horarioAtual = System.currentTimeMillis()
val horarioAlarme = horarioAtual + (minutos * 60 * 1000)

// Converte para Calendar
val calendar = Calendar.getInstance()
calendar.timeInMillis = horarioAlarme
val hora = calendar.get(Calendar.HOUR_OF_DAY)
val minuto = calendar.get(Calendar.MINUTE)
```

### 3️⃣ **Dispara Intent para Google Relógio**
```kotlin
Intent(AlarmClock.ACTION_SET_ALARM).apply {
    setPackage("com.google.android.deskclock")
    putExtra(AlarmClock.EXTRA_HOUR, hora)
    putExtra(AlarmClock.EXTRA_MINUTES, minuto)
    putExtra(AlarmClock.EXTRA_MESSAGE, titulo)
    putExtra(AlarmClock.EXTRA_SKIP_UI, true)  // 🔑 ESSENCIAL
}

context.startActivity(intent)
```

### 4️⃣ **Google Relógio Recebe**
- Lê a Intent
- Cria alarme com título da reunião
- Na hora certa: toca (ignorando modo silencioso)
- Usuário clica "Dispensar"
- **Alarme desaparece automaticamente** (porque `EXTRA_SKIP_UI=true`)

---

## 🚀 Por que Funciona

### ✅ Por que cria em silêncio?
- `EXTRA_SKIP_UI = true` diz ao Google Relógio: "crie sem abrir a UI"

### ✅ Por que some da lista?
- Alarmes criados com `SKIP_UI` **sem dias de repetição** desaparecem ao dispensar
- Regra nativa do Android/Google Relógio

### ✅ Por que funciona em background?
- `NotificationListenerService` é um sistema do Android que acorda sempre que há notificação
- Não gasta bateria (é otimizado pelo SO)

### ✅ Por que funciona no Samsung A15?
- `SYSTEM_ALERT_WINDOW`: Permite disparar Intent mesmo com tela apagada
- `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`: Impede Samsung de matar o app
- Testado especificamente para One UI

---

## 📦 Estrutura de Pastas

```
AgendaAlarm/
├── app/
│   ├── src/main/
│   │   ├── java/com/exemplo/agendaalarm/
│   │   │   ├── NotificationListenerService.kt    (Core 1)
│   │   │   ├── AgendarAlarmeHelper.kt             (Core 2)
│   │   │   ├── MainActivity.kt                     (UI)
│   │   │   ├── AlarmActivity.kt                    (UI)
│   │   │   └── AlarmReceiver.kt                    (Suporte)
│   │   │
│   │   ├── res/layout/
│   │   │   ├── activity_main.xml                   (UI Principal)
│   │   │   └── activity_alarm.xml                  (UI Alarme)
│   │   │
│   │   ├── res/values/
│   │   │   ├── strings.xml
│   │   │   └── styles.xml
│   │   │
│   │   └── AndroidManifest.xml                     (Configuração)
│   │
│   ├── build.gradle.kts                            (Build Config)
│   └── proguard-rules.pro
│
├── gradle/wrapper/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
│
└── Documentação
    ├── README.md
    ├── SETUP_SDK.md
    ├── COMECE_AQUI.txt
    └── ARQUITETURA.md (este arquivo)
```

---

## 🔄 Fluxo Visual

```
Usuário                Android SO         Google Agenda      Seu App         Google Relógio
  │                      │                    │                 │                   │
  │ Recebe lembrete      │                    │                 │                   │
  ├──────────────────────┼────────────────────┤                 │                   │
  │                      │  Notificação POST  │                 │                   │
  │                      ├─────────────────────────────────────►│                   │
  │                      │                    │      Listener Service ativa         │
  │                      │                    │                 ├─ Lê título        │
  │                      │                    │                 ├─ Calcula time     │
  │                      │                    │                 └─ Monta Intent     │
  │                      │                    │                 │                   │
  │                      │                    │                 ├──────────────────►│
  │                      │                    │                 │  ACTION_SET_ALARM │
  │                      │                    │                 │  SKIP_UI=true     │
  │                      │                    │                 │  EXTRA_HOUR/MIN   │
  │                      │                    │                 │  EXTRA_MESSAGE    │
  │                      │                    │                 │                   │
  │                      │                    │                 │      Alarme criado│
  │                      │                    │                 │      sem UI       │
  │                      │                    │                 │                   │
  │                      │                    │      [9 minutos depois...]           │
  │                      │                    │                 │                   │
  │                      │                    │                 │      Toca alarme! │
  │◄──────────────────────────────────────────────────────────────────────────────│
  │ [Clica dispensar]    │                    │                 │                   │
  │                      │                    │                 │                   │
  │                      │                    │                 │      Desaparece   │
  │                      │                    │                 │      da lista ✓   │
```

---

## 🧪 Como Testar

1. No app, clique em "Testar Alarme"
2. Aguarde 9 minutos (ou o tempo que configurou)
3. O Google Relógio dispara automaticamente
4. Clique em "Dispensar"
5. Verifique que o alarme desapareceu da lista

---

## 🛠️ Possíveis Expansões

1. **UI customizada para alarme**: Atualmente o Google Relógio toca. Poderia ter uma tela própria.
2. **Notificações de múltiplos calendários**: Suportar Outlook, Teams, etc.
3. **Silenciar automaticamente**: Disparar silenciosamente sem soar.
4. **Histórico de reuniões**: Log das reuniões detectadas.
5. **Integração com Google Calendar API**: Pegar hora exata da reunião.

---

**Versão**: 1.0  
**Última atualização**: 2026-12-07  
**Mantido em**: Kotlin + Android 26+
