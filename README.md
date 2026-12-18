# Eclipsia: Reino do Eclipse

Mod para **Minecraft Java 26.4** com **NeoForge 26.4.0.34-beta** (Java 25).

## Conteúdo
- **Dimensão Eclipse** (eterno eclipse; céu estrelado, 3 biomas: Vastidão Umbral, Clareira Enluarada, Véu de Brasas). Entre com o **Astrolábio do Eclipse** (botão direito; recarga de 5 s).
- **Mobs**: Medusa Lunar (voa; Pulso Gravitacional faz você levitar e cair), Espreitador Umbral (teleporta às suas costas; golpes dão Escuridão), Escaravelho Eclipsado (carapaça frontal reduz 85% do dano; ataque pelas costas; disparada).
- **Estrutura**: Santuário Lunar e Obelisco Umbral (geração aleatória, baú com loot).
- **Chefe**: **Sol Negro, o Devorador de Auroras** — 1000 de vida, 3 fases, limite de 30 de dano por golpe, ataques telegrafados que ignoram armadura, invoca Medusas, chuva de meteoros. Invoque com o **Selo do Sol Negro** (usar em um bloco na dimensão Eclipse). Dropa o **Sol de Bolso Roubado**.
- **Itens**: Lunarita (minério, bloco, fragmento), espada, picareta, Foice Umbral (rouba vida), armadura de Lunarita (conjunto completo: visão noturna, queda lenta, salto), comidas (Bolo da Lua, Charque Umbral, Bala de Medusa), lanterna e blocos, ovos de invocação.
- Idiomas: pt_br e en_us.

## Compilar
```
./gradlew build      # gera build/libs/eclipsia-1.0.0.jar
./gradlew runClient  # testar
```
Requer JDK 25. Coloque o `.jar` na pasta `mods` com NeoForge 26.4 instalado.

## Estrutura de dados
Toda a geração de mundo (dimensão, biomas, minério, estruturas), receitas, loot, tags e conquistas são data-driven em `src/main/resources/data/eclipsia`.
