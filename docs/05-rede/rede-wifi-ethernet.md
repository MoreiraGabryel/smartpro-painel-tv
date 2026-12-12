# Rede

| Interface | Estado | Detalhes | Prova |
|---|---|---|---|
| `wlan0` | UP, em uso | 192.168.x.x/24, MAC xx:xx:xx:xx:xx:xx, driver `xradio_wlan`, módulo `xr819` | ✔ `cat /sys/class/net/wlan0/address`, `lsmod` · ◐ 05 |
| `eth0` | **DOWN, sem cabo** | MAC xx:xx:xx:xx:xx:xx, driver `sunxi-gmac` | ✔ `carrier=0`, `operstate=down` · ◐ 05 |
| `p2p-dev-wlan0` | — | Wi-Fi Direct | ◐ 05 |

- Chip Wi-Fi: **XRadio XR819** em SDIO (`mmc2`, id 0x0020/0x2281). Esse chip é só 2,4 GHz (ext, a confirmar).
- Roteador/gateway: 192.168.x.x. DHCP ativo. SSID e BSSID redigidos nos brutos.

## Portas em escuta no aparelho ◐ 05
| Porta | Serviço |
|---|---|
| tcp 5555 | `adbd` (**sem autenticação**) |
| tcp 14035 | desconhecido |
| udp 40003, udp 5353 | desconhecido / mDNS |

Observação: o `adb` por rede **abriu depois** de você ativar a depuração; antes, a porta 5555 recusava conexão.
