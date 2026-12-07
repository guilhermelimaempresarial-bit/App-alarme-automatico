# 🎨 Design do Agenda Alarm

Documentação visual e estilística do app.

---

## 🤖 Ícone da Aplicação

### Design do Ícone

O ícone foi criado como um **robô do Android minimalista** com:

- **Fundo**: Preto (#000000)
- **Foreground**: Cabeça do robô em branco (#FFFFFF)
- **Estilo**: Minimalista e moderno

### Componentes do Ícone

```
┌─────────────────────────────────────┐
│                                     │
│      ◯             ◯                │
│   (orelha)      (orelha)            │
│                                     │
│    ●                 ●              │
│   (olho)           (olho)           │
│                                     │
│         ═══════════════             │
│          (sorriso)                  │
│                                     │
└─────────────────────────────────────┘
      (Fundo Preto)
```

### Arquivos do Ícone

- `ic_launcher_background.xml` - Fundo preto
- `ic_launcher_foreground.xml` - Robô branco (rosto)
- `mipmap-anydpi-v26/ic_launcher.xml` - Versão Android 8.0+
- `mipmap-anydpi-v33/ic_launcher.xml` - Versão Android 13+

---

## 🎨 Paleta de Cores

### Cores Principais

| Uso | Cor | Código |
|-----|-----|--------|
| Primária | Azul | `#2196F3` |
| Primária Escura | Azul Escuro | `#1976D2` |
| Destaque | Laranja | `#FF9800` |

### Cores Neutras

| Uso | Cor | Código |
|-----|-----|--------|
| Fundo | Cinza Claro | `#FAFAFA` |
| Fundo Escuro | Cinza | `#F5F5F5` |
| Cards | Branco | `#FFFFFF` |
| Texto Principal | Preto | `#212121` |
| Texto Secundário | Cinza | `#757575` |
| Divisor | Cinza Claro | `#EEEEEE` |

### Cores de Status

| Status | Cor | Código |
|--------|-----|--------|
| Sucesso | Verde | `#4CAF50` |
| Aviso | Laranja | `#FF9800` |
| Erro | Vermelho | `#F44336` |
| Info | Azul | `#2196F3` |

---

## 📐 Tipografia

### Tamanhos de Texto

| Tipo | Tamanho | Uso |
|------|---------|-----|
| Headline | 28sp | Não usado atualmente |
| Título | 24sp | Título principal "Agenda Alarm" |
| XLarge | 20sp | Campo de entrada (minutos) |
| Large | 16sp | Nomes de seções |
| Medium | 14sp | Texto padrão e rótulos |
| Small | 12sp | Descrições e avisos |

---

## 🎯 Layout

### Estrutura Vertical (Portrait)

```
┌──────────────────────────────┐
│   📱 Header Card             │  ← Título + Descrição
├──────────────────────────────┤
│                              │
│   ⏰ Configuração            │  ← Input + Botão Salvar
│   [9] minutos                │
│   [💾 Salvar]                │
│                              │
├──────────────────────────────┤
│                              │
│   🔐 Permissões              │  ← 3 Botões de Permissão
│   [1️⃣ Notificações]          │
│   [2️⃣ Sobrepor Apps]         │
│   [3️⃣ Economia Bateria]      │
│                              │
├──────────────────────────────┤
│                              │
│   [🧪 Testar Alarme]         │  ← Botão Teste
│                              │
├──────────────────────────────┤
│                              │
│   ℹ️ Como usar               │  ← Informações
│   1. Clique em cada...       │
│   2. Configure tempo...      │
│                              │
└──────────────────────────────┘
```

### Estrutura Horizontal (Landscape)

```
┌──────────────────────────────────────────────┐
│   📱 Header Card (completo)                  │
├──────────────────────────────────────────────┤
│                                              │
│  ┌──────────────┐  ┌──────────────────────┐ │
│  │ ⏰ Config    │  │ 🔐 Permissões        │ │
│  │ [9]          │  │ [1️⃣] [2️⃣] [3️⃣]      │ │
│  │ [Salvar]     │  │ [🧪 Testar]          │ │
│  └──────────────┘  └──────────────────────┘ │
│                                              │
└──────────────────────────────────────────────┘
```

---

## 🎨 Componentes de UI

### Cards

- **Background**: Branco (#FFFFFF)
- **Padding**: 16dp (espaçamento interno)
- **Elevation**: 2-4dp (sombra)
- **Border Radius**: 16dp (cantos arredondados)

### Botões

**Primários** (Azul #2196F3):
- Texto: Branco
- Altura: 48dp
- Border Radius: 8dp
- Elevation: 2dp

**Destaque** (Laranja #FF9800):
- Uso: Botão "Testar Alarme"
- Mesmo estilo dos primários

### Campo de Entrada

- **Background**: Cinza claro (#F5F5F5)
- **Border**: Cinza (#EEEEEE), 1dp
- **Border Radius**: 8dp
- **Padding**: 8dp
- **Altura**: 56dp

---

## 🎪 Espaçamento (Dimens)

```
Extra Small:   4dp
Small:         8dp
Medium:       16dp (padrão)
Large:        24dp
Extra Large:  32dp
```

---

## ✨ Efeitos e Animações

### Buttons
- `stateListAnimator="@null"` - Remove animação padrão Android
- Podem ser adicionados ripple effects no futuro

### Cards
- Elevation para criar profundidade
- Sem animações na versão atual (pode ser expandido)

---

## 📱 Responsive Design

### Breakpoints

**Portrait (< 600dp)**:
- Máxima largura: 100%
- Padding: 16dp em todos os lados
- Cards empilhados verticalmente

**Landscape (> 600dp)**:
- Layout horizontal para economizar espaço
- Cards lado a lado
- Botões em linha

**Tablet (> 800dp)**:
- Pode ser expandido no futuro
- Layout em grade

---

## 🌙 Tema Escuro (Futuro)

Estrutura preparada para suportar modo escuro:

```
Cores podem ter variantes:
  - colors.xml (claro)
  - colors-night.xml (escuro)
```

---

## 📐 Dimensões Específicas

### Alturas

| Componente | Altura |
|------------|--------|
| Button | 48dp |
| Input Field | 56dp |
| Spacing Large | 24dp |

### Raios de Canto

| Componente | Raio |
|------------|------|
| Botões | 8dp |
| Cards | 16dp |
| Input | 8dp |

---

## 🎓 Hierarquia Visual

**De mais importante para menos:**

1. **Título** (Agenda Alarm) - Azul, 24sp, Bold
2. **Botões de Ação** - Azul/Laranja, 48dp altura
3. **Labels** - Preto, 14-16sp
4. **Descrições** - Cinza, 12sp
5. **Fundo** - Cinza claro, neutro

---

## 📖 Consistência

### Padrões Mantidos

✓ Cores consistentes em todo o app  
✓ Tamanhos de fonte padronizados  
✓ Espaçamentos uniformes (múltiplos de 8dp)  
✓ Border radius consistente  
✓ Elevation para profundidade visual  

### Próximos Passos (Opcional)

- [ ] Adicionar animações ao abrir/fechar
- [ ] Suporte a tema escuro
- [ ] Ícones customizados por ação
- [ ] Gradientes nos cards
- [ ] Transitions entre telas

---

## 🔧 Arquivos de Design

**Cores**:
- `values/colors.xml` - Paleta de cores

**Dimensões**:
- `values/dimens.xml` - Tamanhos e espaçamentos

**Drawables**:
- `button_primary.xml` - Estilo botão primário
- `button_accent.xml` - Estilo botão destaque
- `card_background.xml` - Estilo card
- `input_background.xml` - Estilo input
- `ic_launcher_*.xml` - Ícones

**Layouts**:
- `layout/activity_main.xml` - Portrait (padrão)
- `layout-land/activity_main.xml` - Landscape

**Temas**:
- `values/styles.xml` - Tema do app

---

**Versão**: 1.0  
**Data**: 2026-12-07  
**Status**: ✅ Completo e funcional
