# Shadow Menu para 26.1

- `shadowmenu.base` e `shadowmenu.mixin`: parte fixa, só muda ao reiniciar o jogo.
- `shadowmenu.client`: menu, HUD e funções. Troca-se com o jogo aberto.

No `.jar`, `shadowmenu.client` fica dentro de `live/`, com um `live/info.txt` (versão, número `Live.API` e impressão digital das texturas). O `compilar.sh` mostra os passos; o `build.gradle` sozinho ainda não os faz. Se a parte fixa mudar, sobe `Live.API`.
