# Pesquisa: trocar a ROM sem porta USB (2026-12-12)

Pergunta do dono: dá para instalar uma ROM nova (Linux) sem USB, mantendo controle por rede, sem virar tijolo?
Duas pesquisas independentes, com fontes conferidas (✔ = abri a fonte ou reproduzi no aparelho).

## Resposta curta
1. **Não existe caminho documentado e testado para trocar a ROM só por rede.** Todos os métodos achados exigem USB, cartão microSD ou UART.
2. **Linux "de verdade" neste hardware está imaturo:** o Wi-Fi do aparelho (XR819) não tem driver no kernel mainline, e HDMI/Ethernet ainda dão problema nos boxes H313 mais parecidos.
3. **Caminho de menor risco:** manter o Android e rodar Linux dentro dele (Termux + proot) com SSH. Não altera o sistema.
4. **Sem firmware de fábrica do PROSB3000** (não achado) e sem root, **não há backup nem volta** se uma gravação falhar.

Arquivos: [métodos de instalação](01-metodos-instalacao.md) · [candidatos Linux](02-linux-candidatos.md) · [caminhos ranqueados](03-caminhos-ranqueados.md)
