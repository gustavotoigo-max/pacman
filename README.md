# Gulpy — Labirinto Neon

Jogo de labirinto original para celular (HTML5, sem dependências).

- **Jogar:** abra `index.html` no navegador do celular (ou hospede a pasta, ex. GitHub Pages).
- **Instalar:** no Chrome/Safari use "Adicionar à tela inicial"; funciona offline.
- **Controles:** deslize o dedo em qualquer lugar da tela, use o controle na tela (🎮 liga/desliga) ou as setas/WASD no teclado. `P` pausa.

Coma todas as sementes, pegue a pimenta ✸ para poder comer os Zumbots, colete as gemas bônus e ganhe uma vida extra aos 10.000 pontos.

## Personagens

Na tela inicial dá para escolher entre **Bolha**, **Fantasminha** (cor aleatória a cada partida; toque de novo para sortear outra), **Gatinho** e **Pintinho**.

## APK para Android

O APK pronto fica em [`dist/gulpy.apk`](dist/gulpy.apk). Baixe no celular, abra e permita "instalar apps desconhecidos" quando o Android pedir.

Para gerar de novo depois de mudar o jogo (Ubuntu/Debian):

```bash
sudo apt-get install aapt apksigner zipalign dalvik-exchange android-sdk-platform-23 default-jdk
./android/build.sh
```

O app é um WebView que roda o `index.html` embutido. Ele é assinado com uma chave de teste (`android/gulpy-debug.keystore`, senha `gulpy123`) que fica no repositório, para que as próximas versões instalem por cima da anterior.
