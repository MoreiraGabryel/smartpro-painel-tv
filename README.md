# Smart Pro (PROSB3000/16GB): reaproveitando uma TV box Android sem USB

Registro de um trabalho feito num **Proeletronic "Smart Pro" PROSB3000/16GB** (Allwinner H313, Android 10, 32 bits) que tinha perdido a função original. Aqui estão o mapa do hardware, a pesquisa sobre trocar o sistema e um app (APK) que transforma a caixa num **mostrador do painel Pixel Agents** (Team Mode) controlado pelo controle remoto.

Se você tem a mesma caixa (ou outra com o mesmo SoC), os documentos e os limites abaixo podem poupar tempo. **Tudo foi feito sem root, sem mexer no boot e sem reiniciar o aparelho.** Nada aqui foi testado em outro modelo.

> **Aviso.** Use por sua conta e risco. Não existe firmware de fábrica público desta caixa, então uma instalação errada pode deixá-la inutilizável sem como recuperar. Este repositório não ensina a gravar ROM.

## Créditos e o que é nosso
**O painel é obra de terceiros.** O **[Pixel Agents](https://github.com/pixel-agents-hq/pixel-agents)** (site: pixel-agents.com), que mostra os agentes de código como personagens pixel-art num escritório, foi criado por **Pablo De Lucca** e colaboradores, sob licença MIT. A arte dos personagens se baseia no *Metro City Free Top-Down Character Pack*, de **JIK-A-4**. Este repositório **não contém nem modifica** o Pixel Agents e não é afiliado a ele. Se você gosta do painel, dê uma estrela no projeto original.

**Tudo o que está neste repositório é trabalho próprio**, e é o que faz o painel funcionar numa caixa antiga e limitada:
- **Mapa completo do hardware** de uma TV box sem documentação pública, levantado só por rede e sem root.
- **Pesquisa de troca de ROM/Linux sem USB**, com os caminhos descartados e o porquê.
- **Descoberta de que o navegador do sistema não consegue abrir o painel** (WebView 80 não entende `||=`, `&&=` e `??=`) e a solução: um **APK próprio com GeckoView** de 32 bits.
- **Fluidez 3× maior** (de ~3,9 para ~12,4 fps) tirando a composição da GPU Mali, com nove alavancas medidas uma a uma, inclusive as que não funcionaram.
- **Controle remoto de verdade:** escala, volume, música e um **modo mouse** (clique e arrasto travado para centralizar o painel) que funciona com o botão de mouse do controle infravermelho.
- **Correção dos sons de status:** o áudio do navegador ficava bloqueado até um toque que o controle nunca dá; achamos a causa e liberamos o autoplay.
- **Tela de espera e reconexão automática**, build sem Gradle e documentação com o que foi provado e o que não foi.

## O que tem aqui
| Pasta | Conteúdo |
|---|---|
| [`docs/`](docs/) | Hardware levantado por `adb` (somente leitura), glossário, pesquisa de ROM/Linux, segurança e melhorias sem root |
| [`docs/11-painel-tv/`](docs/11-painel-tv/painel-no-aparelho.md) | Testes do painel na TV: por que o navegador do sistema falha, o que funcionou, medições de fluidez |
| [`app/`](app/) | Código-fonte e script de build do APK "Painel Time" |
| [`LIMITACOES.md`](LIMITACOES.md) | O que **não** funciona, o que não foi provado e riscos |
| [`evidencias/`](evidencias/) | Capturas de tela |
| [`reiniciar-paineis.sh`](reiniciar-paineis.sh) | Build e reinício do painel no PC e do app na TV depois de uma mudança |

## Resumo do aparelho
- Allwinner **H313** (4× Cortex-A53), GPU Mali-G31, **2 GB RAM**, eMMC ~16 GB, **Android 10, userspace 32 bits** (`armeabi-v7a`).
- Wi-Fi XRadio XR819 e Ethernet; controle remoto **infravermelho**; **sem porta USB acessível** e sem bateria.
- Build `userdebug` com `test-keys`, SELinux Permissive, mas **sem root**. `adb` por rede **sem autenticação** na porta 5555 depois de ligar a depuração.
- Navegador do sistema (Chrome 72 / WebView 80) antigo demais para apps web modernos.

## O que o APK faz
- Abre em **tela cheia** o painel Pixel Agents (somente leitura) servido por um PC na mesma rede.
- Usa **GeckoView** (Firefox embutido, 32 bits) porque o WebView 80 não executa o JavaScript do painel. A composição por software dá ~12 fps, contra ~4 fps com a GPU Mali.
- Mostra "aguardando painel…" e reconecta sozinho quando o painel volta.
- **Controle remoto:** ↑/↓ mudam a escala, os botões de volume ajustam o volume, OK liga/pausa a música. O botão de **mouse** do controle liga o modo mouse do sistema: clique como no PC, e OK segurado por 0,6 s trava o arrasto para centralizar o painel.

## Como usar (resumo)
1. No aparelho: ative a depuração de rede e conecte pelo PC: `adb connect <ip-da-caixa>:5555`.
2. Tenha o painel rodando no PC na porta 3100 (`127.0.0.1:3100`) e encaminhe a porta: `adb -s <ip>:5555 reverse tcp:3100 tcp:3100` (refazer se o `adb` reiniciar ou a caixa religar).
3. Construa o APK (veja [`app/DEPENDENCIAS.md`](app/DEPENDENCIAS.md)) e instale: `adb -s <ip>:5555 install -r app/painel-time.apk`.
4. Abra "Painel Time" no menu da TV. Desinstalar: `adb uninstall br.local.tvpainel`.

O painel em si (Pixel Agents) **não faz parte deste repositório**.

## Reiniciar os painéis depois de uma mudança
O script `reiniciar-paineis.sh` faz o build do Pixel Agents, reinicia o painel no PC, limpa o cache e reabre o app na TV e abre uma aba nova do painel no PC, sem cache.

```
PIXEL_AGENTS_DIR=/caminho/do/pixel-agents TV=<ip-da-caixa>:5555 ./reiniciar-paineis.sh
```

- `PIXEL_AGENTS_DIR` é obrigatória. `PORT` vale 3100 por padrão. `TV` é opcional: sem ela, o script usa o aparelho adb padrão, ou pula a TV se não houver nenhum.
- `pm clear` apaga só os dados do app na TV. O volume e o clima do rádio voltam ao padrão.
- O visual do escritório (`~/.pixel-agents/layout.json` e outros arquivos da mesma pasta) fica no PC e não é tocado. Ainda assim, faça backup de `~/.pixel-agents` antes de mudanças.

## Estado das provas
Cada afirmação nos documentos tem uma coluna de prova: ✔ reproduzido de novo por quem escreveu, ◐ medição coletada e não repetida, *ext* conhecimento externo. Leia os números como medições de um único aparelho, não como garantia.

## Privacidade
Os documentos foram limpos de número de série, MACs, IPs e nome de rede. Os dados brutos dos comandos (`99-dados-brutos`) **não** foram publicados por conterem esses dados. Antes de publicar suas próprias saídas, revise-as.

## Licenças de terceiros
O APK embute **GeckoView** (Mozilla, MPL 2.0), bibliotecas **androidx** e **Kotlin** (Apache 2.0) e **SnakeYAML** (Apache 2.0). O código em `app/` e os textos deste repositório estão sob a licença MIT (veja `LICENSE`).
