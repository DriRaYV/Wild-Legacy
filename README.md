# Wild Legacy

Wild Legacy is a Minecraft wildlife mod focused on giving animals distinctive behavior, progression, useful items, and small stories in the world.

Version **1.0.0** is the **Elephant Update**. It introduces wild elephant herds, taming and breeding, riding equipment, elephant resources, a reinforced lead, abandoned circus structures, an animal rescue challenge, and the Protector's Whistle reward.

> Built for Minecraft **26.4.1**, NeoForge **26.4.1.3-beta**, Java **25**, and GeckoLib **5.6**.

## Languages

- [English](#english)
- [Português](#português)

---

# English

## Version 1 overview

Wild Legacy 1.0.0 is centered on elephants. This release aims to make elephants feel like complete animals rather than simple decorative mobs.

Features include:

- Wild elephant herds in savanna biomes.
- Herd movement and separation behavior.
- Progressive taming through feeding.
- Breeding and baby growth.
- Elephant blankets and player-controlled riding.
- A Strong Lead required for elephants.
- Elephant leather, ivory, raw meat, and cooked meat.
- Naturally generated abandoned circuses.
- Captive elephant rescue gameplay.
- The **Freedom for the Giants** advancement.
- The **Protector's Whistle** unique reward.
- English and Brazilian Portuguese translations.

## Requirements

### Players

- Minecraft Java Edition 26.4.1.
- NeoForge 26.4.1.3-beta or a compatible 26.4.1 build.
- GeckoLib for NeoForge 26.4, version 5.6.
- Java 25 when launching outside the standard Minecraft launcher environment.

### Developers

- JDK 25.
- IntelliJ IDEA or another Gradle-compatible Java IDE.
- An internet connection for the first Gradle setup.

## Installing the mod

1. Install NeoForge for Minecraft 26.4.1.
2. Install the matching GeckoLib 26.4 build.
3. Place the Wild Legacy JAR and GeckoLib JAR in the Minecraft `mods` directory.
4. Start Minecraft using the NeoForge profile.
5. Confirm that **Wild Legacy** appears in the Mods screen.

Wild Legacy must be installed on both the server and every connecting client.

## Starting the development environment

Clone or download the repository, then open its root directory in IntelliJ IDEA.

On Windows:

```powershell
gradlew.bat build
```

On Linux or macOS:

```bash
./gradlew build
```

Useful development tasks:

```powershell
gradlew.bat runClient
gradlew.bat runServer
gradlew.bat compileJava
gradlew.bat build
```

### Automated verification

Run the same clean verification used by GitHub Actions before pushing:

```powershell
gradlew.bat clean build
```

On Linux or macOS:

```bash
./gradlew clean build
```

This compiles the project, runs all JUnit resource contract tests, generates the mod JAR, and creates the JaCoCo coverage report. Test results are written to `build/reports/tests/test/`, coverage to `build/reports/jacoco/test/html/`, and the JAR to `build/libs/`.

The `Verify` GitHub Actions workflow runs automatically for every push and pull request, and can also be started manually from the repository's **Actions** tab. It uploads test and coverage reports even when verification fails, and uploads the built mod when verification succeeds. To prevent unverified changes from being merged, enable branch protection for the main branch and require the **Tests and build (Java 25)** status check.

`ResourceContractTest` checks that each recipe has a matching advancement that can unlock it through an inventory change.

If dependencies become corrupted or outdated:

```powershell
gradlew.bat --refresh-dependencies
```

To clear generated build output without deleting source code:

```powershell
gradlew.bat clean
```

## Elephants

### Natural spawning

Elephants spawn naturally in savanna biomes in herds of approximately two to four animals.

The custom spawner:

- Searches for safe, loaded savanna terrain near players.
- Keeps herds away from the player's immediate position.
- Prevents excessive local elephant populations.
- Respects the `doMobSpawning` game rule.
- Requires a valid animal-spawnable block and sufficient light.

### Base attributes

- Maximum health: 60.
- Attack damage: 8.
- Movement speed: 0.22.
- Follow range: 24 blocks.
- Improved one-block stepping and water movement.

Elephants defend themselves when attacked. A tamed elephant does not intentionally attack its owner.

### Herd behavior

Elephants look for nearby members of their species and try to remain together. They also maintain personal space so multiple elephants do not remain stacked inside one another. Stable separation destinations prevent repeated spinning or orbiting on land.

### Elephant food

Elephants accept:

- Apples.
- Melon slices.
- Carrots.
- Beetroots.
- Potatoes.
- Pumpkins.
- Sweet berries.

Feeding heals an elephant by 6 health points.

### Taming

Wild adult elephants are tamed by repeatedly feeding them elephant food. Taming is progressive:

- Early attempts have a low success chance.
- Every valid feeding increases trust.
- The chance rises with each attempt.
- Taming is guaranteed by the twelfth valid attempt.

Happy particles indicate growing trust. The player receives a message when the elephant is successfully tamed.

### Babies and breeding

- Compatible food can put adult elephants into breeding mode.
- Two eligible adults can produce a baby elephant.
- Baby elephants render at half adult scale.
- Feeding a baby advances its growth by 120 seconds and heals it.

### Recipe book

Each recipe appears in the recipe book when you obtain the corresponding item. You can unlock it before gathering all the ingredients.

| Item obtained | Recipe unlocked |
| --- | --- |
| Leather (`minecraft:leather`) | Elephant Blanket |
| Lead (`minecraft:lead`) | Strong Lead |
| Raw Elephant Meat | Cooked Elephant Meat |

### Elephant Blanket

The Elephant Blanket is the riding equipment used by tamed elephants.

Crafting recipe:

```text
Leather  Carpet  Leather
Leather  Leather Leather
```

Rules:

- Only the owner can equip it.
- The elephant must be tamed and fully grown.
- Use the blanket directly on the elephant to equip it.
- Use an empty hand while sneaking to remove it.
- The blanket is returned to the player or dropped if the inventory is full.
- The blanket has a visible texture on the elephant.

### Riding

Use an empty hand on an adult, owned elephant wearing a blanket to mount it. The owner controls forward movement and turning. Backward movement is intentionally slower.

## Strong Lead

Elephants cannot be attached with the normal Minecraft lead. They require the **Strong Lead**.

Crafting recipe:

```text
       Iron Ingot
Iron   Lead       Iron
       Iron Ingot
```

The Strong Lead:

- Can attach elephants.
- Also works on creatures that normally accept a regular lead.
- Transfers an elephant between the player and a fence knot.
- Drops as a Strong Lead when an elephant's reinforced leash breaks.
- Is consumed when attached in survival mode.

## Elephant resources

Elephants have small randomized drops:

| Item | Amount | Use in version 1 |
| --- | ---: | --- |
| Elephant Leather | 0–2 | Future crafting material. |
| Ivory | 0–1 | Future crafting material. |
| Raw Elephant Meat | 1–3 | Food and cooking ingredient. |

### Elephant meat

- Raw Elephant Meat restores 2 hunger points with low saturation.
- Cooked Elephant Meat restores 8 hunger points with high saturation.
- Raw meat smelts for 200 ticks and grants 0.35 experience.
- An elephant killed while burning drops cooked meat instead of raw meat.

Elephant leather and ivory are reserved for future recipes so their uses can be designed alongside later animals and progression systems.

## Abandoned circuses

Abandoned circuses are large world-generated structures that tell part of the version 1 elephant story.

They may generate in:

- Plains.
- Sunflower plains.
- Savannas.
- Savanna plateaus.
- Meadows.

The structure is projected onto the terrain and includes a foundation layer. A captive elephant is saved as part of the template.

Development commands:

```mcfunction
/locate structure wildlegacy:abandoned_circus
/place structure wildlegacy:abandoned_circus
```

Previously generated chunks are not updated when the template changes. Test updates in new chunks or place a fresh structure.

## Captive elephant rescue

The circus elephant uses the entity tag:

```text
wildlegacy_circus_captive
```

The captive elephant:

- Is persistent and does not naturally despawn.
- Automatically attaches to the nearest fence when the structure loads.
- Remains still while attached as a captive.
- Can be rescued with the Strong Lead.
- Can reward a rescue only once.

When the player attaches the captive elephant with a Strong Lead, the mod:

1. Removes the captive state.
2. Marks the elephant as rescued.
3. Grants the **Freedom for the Giants** advancement.
4. Gives the player a Protector's Whistle.
5. Displays a rescue message.

Development commands:

```mcfunction
/tag @e[type=wildlegacy:elephant,sort=nearest,limit=1] add wildlegacy_circus_captive
/data merge entity @e[type=wildlegacy:elephant,sort=nearest,limit=1] {PersistenceRequired:1b}
/advancement revoke @s only wildlegacy:rescue_elephant
```

## Protector's Whistle

The Protector's Whistle is a rare, non-craftable rescue reward.

When used:

- It searches 48 blocks around the player.
- It affects only tamed elephants owned by that player.
- Called elephants follow their owner for 30 seconds.
- The whistle has a 10-second cooldown.
- A message reports whether any elephants heard the call.

## Creative inventory

The **Wild Legacy Emblem** is the icon for both the creative tab and the root advancement. The following items appear in the Wild Legacy tab and their respective vanilla categories.

- Elephant Spawn Egg: Spawn Eggs.
- Elephant Blanket, Strong Lead, and Protector's Whistle: Tools and Utilities.
- Elephant Leather and Ivory: Ingredients.
- Raw and Cooked Elephant Meat: Food and Drinks.

## Project structure

```text
src/main/java/com/wildlegacy/
├── entity/                 Elephant entity, registration, and AI
├── item/                   Mod items and item behavior
├── world/                  Biome and natural spawn systems
└── WildLegacy.java         Main mod entry point

src/main/resources/
├── assets/wildlegacy/      Textures, models, animations, and translations
└── data/wildlegacy/        Recipes, loot, tags, advancements, and structures
```

## Current scope

Version 1 is deliberately focused on elephants. Elephant leather and ivory will receive recipes in later updates. Future Wild Legacy versions can expand the ecosystem with more animals, structures, and interactions.

## License

You may play, study and privately modify Wild Legacy for personal, noncommercial use. Share the official download link. Redistributing the mod or a modified build, even for free, or monetizing it requires prior written permission. See the [Wild Legacy license](LICENSE) and the separate [template license](TEMPLATE_LICENSE.txt).

---

# Português

## Visão geral da versão 1

Wild Legacy 1.0.0 é a **Atualização dos Elefantes**. O objetivo é fazer com que os elefantes sejam animais completos, e não apenas criaturas decorativas.

Esta versão inclui:

- Manadas de elefantes selvagens nas savanas.
- Comportamentos de manada e separação.
- Domesticação progressiva por alimentação.
- Reprodução e crescimento dos filhotes.
- Tapete de elefante e montaria controlada pelo jogador.
- Laço Forte obrigatório para elefantes.
- Couro de elefante, marfim, carne crua e carne assada.
- Circos abandonados gerados naturalmente.
- Sistema de resgate do elefante cativo.
- Conquista **“Liberdade para os Gigantes”**.
- Recompensa exclusiva **Apito do Protetor**.
- Traduções em inglês e português brasileiro.

## Requisitos

### Jogadores

- Minecraft Java Edition 26.4.1.
- NeoForge 26.4.1.3-beta ou uma versão 26.4.1 compatível.
- GeckoLib para NeoForge 26.4, versão 5.6.
- Java 25 ao iniciar fora do ambiente padrão do launcher do Minecraft.

### Desenvolvedores

- JDK 25.
- IntelliJ IDEA ou outra IDE Java compatível com Gradle.
- Conexão com a internet durante a primeira configuração do Gradle.

## Instalando o mod

1. Instale o NeoForge para Minecraft 26.4.1.
2. Instale a versão correspondente do GeckoLib para 26.4.
3. Coloque os JARs do Wild Legacy e do GeckoLib na pasta `mods`.
4. Inicie o Minecraft com o perfil do NeoForge.
5. Confirme que **Wild Legacy** aparece na tela de Mods.

Wild Legacy deve estar instalado no servidor e em todos os clientes conectados.

## Inicializando o ambiente de desenvolvimento

Clone ou baixe o repositório e abra sua pasta raiz no IntelliJ IDEA.

No Windows:

```powershell
gradlew.bat build
```

No Linux ou macOS:

```bash
./gradlew build
```

Tarefas úteis:

```powershell
gradlew.bat runClient
gradlew.bat runServer
gradlew.bat compileJava
gradlew.bat build
```

### Verificação automatizada

Antes de enviar alterações, execute localmente a mesma verificação limpa usada pelo GitHub Actions:

```powershell
gradlew.bat clean build
```

No Linux ou macOS:

```bash
./gradlew clean build
```

Esse comando compila o projeto, executa todos os testes de contrato JUnit, gera o JAR do mod e cria o relatório de cobertura JaCoCo. Os resultados ficam em `build/reports/tests/test/`, a cobertura em `build/reports/jacoco/test/html/` e o JAR em `build/libs/`.

O workflow `Verify` do GitHub Actions roda automaticamente em todo push e pull request e também pode ser iniciado manualmente pela aba **Actions** do repositório. Ele publica os relatórios mesmo quando a verificação falha e publica o mod compilado quando tudo passa. Para impedir merges sem verificação, ative a proteção da branch principal e torne obrigatório o status **Tests and build (Java 25)**.

O teste `ResourceContractTest` verifica se cada receita tem um progresso correspondente que permite desbloqueá-la por meio de uma mudança no inventário.

Para atualizar dependências:

```powershell
gradlew.bat --refresh-dependencies
```

Para limpar o build sem apagar o código-fonte:

```powershell
gradlew.bat clean
```

## Elefantes

### Geração natural

Elefantes aparecem naturalmente nas savanas em manadas de aproximadamente dois a quatro animais.

O sistema personalizado:

- Procura terreno seguro e carregado de savana próximo aos jogadores.
- Mantém as manadas afastadas da posição imediata do jogador.
- Evita populações locais excessivas.
- Respeita a regra `doMobSpawning`.
- Exige bloco válido para animais e iluminação suficiente.

### Atributos básicos

- Vida máxima: 60.
- Dano de ataque: 8.
- Velocidade de movimento: 0,22.
- Alcance de acompanhamento: 24 blocos.
- Capacidade aprimorada de subir um bloco e se movimentar na água.

Elefantes se defendem quando atacados. Um elefante domesticado não ataca intencionalmente seu dono.

### Comportamento de manada

Elefantes procuram outros membros da espécie e tentam permanecer juntos. Eles também mantêm espaço pessoal para evitar sobreposição. Destinos estáveis de separação evitam rodopios repetidos em terra.

### Alimentos

- Maçãs.
- Fatias de melancia.
- Cenouras.
- Beterrabas.
- Batatas.
- Abóboras.
- Bagas doces.

Cada alimentação recupera 6 pontos de vida.

### Domesticação

Elefantes adultos selvagens são domesticados ao receber repetidamente alimentos de elefante:

- As primeiras tentativas têm chance baixa.
- Cada alimentação válida aumenta a confiança.
- A chance cresce a cada tentativa.
- A domesticação é garantida até a décima segunda tentativa válida.

Partículas felizes indicam o aumento da confiança. Uma mensagem aparece quando a domesticação é concluída.

### Filhotes e reprodução

- Alimentos compatíveis colocam adultos em modo de reprodução.
- Dois adultos elegíveis podem gerar um filhote.
- Filhotes aparecem com metade da escala dos adultos.
- Alimentar um filhote avança seu crescimento em 120 segundos e recupera sua vida.

### Livro de receitas

Cada receita aparece no livro quando você obtém o item correspondente. Você pode desbloqueá-la antes de reunir todos os ingredientes.

| Item obtido | Receita desbloqueada |
| --- | --- |
| Couro comum (`minecraft:leather`) | Tapete de Elefante |
| Laço comum (`minecraft:lead`) | Laço Forte |
| Carne de elefante crua | Carne de elefante assada |

### Tapete de Elefante

O Tapete de Elefante é o equipamento de montaria.

Receita:

```text
Couro  Carpete Couro
Couro  Couro   Couro
```

Regras:

- Somente o dono pode equipá-lo.
- O elefante precisa estar domesticado e adulto.
- Use o tapete diretamente no elefante para equipá-lo.
- Use a mão vazia agachado para removê-lo.
- O tapete volta ao inventário ou cai caso ele esteja cheio.
- O equipamento aparece visualmente sobre o elefante.

### Montaria

Use a mão vazia em um elefante adulto, pertencente ao jogador e equipado com tapete. O dono controla o movimento e a direção. Andar para trás é propositalmente mais lento.

## Laço Forte

Elefantes não aceitam o laço comum. Eles exigem o **Laço Forte**.

Receita:

```text
         Barra de ferro
Ferro    Laço comum    Ferro
         Barra de ferro
```

O Laço Forte:

- Prende elefantes.
- Também funciona em criaturas compatíveis com o laço comum.
- Transfere o elefante entre jogador e cerca.
- Cai como Laço Forte quando a amarra reforçada do elefante rompe.
- É consumido ao prender no modo sobrevivência.

## Recursos do elefante

| Item | Quantidade | Uso na versão 1 |
| --- | ---: | --- |
| Couro de Elefante | 0–2 | Material futuro. |
| Marfim | 0–1 | Material futuro. |
| Carne de Elefante Crua | 1–3 | Alimento e ingrediente. |

### Carne de elefante

- A carne crua recupera 2 pontos de fome e pouca saturação.
- A carne assada recupera 8 pontos de fome e bastante saturação.
- A carne crua assa durante 200 ticks e concede 0,35 de experiência.
- Elefantes mortos queimando derrubam carne assada.

O couro e o marfim estão reservados para receitas futuras.

## Circos abandonados

Circos abandonados são grandes estruturas que contam parte da história da versão 1.

Podem aparecer em:

- Planícies.
- Planícies de girassóis.
- Savanas.
- Platôs de savana.
- Prados.

A estrutura se adapta à superfície, possui fundação própria e inclui um elefante cativo.

Comandos de teste:

```mcfunction
/locate structure wildlegacy:abandoned_circus
/place structure wildlegacy:abandoned_circus
```

Chunks antigos não são atualizados quando o template muda. Use chunks novos ou coloque outra estrutura.

## Resgate do elefante cativo

Tag utilizada:

```text
wildlegacy_circus_captive
```

O elefante cativo:

- É persistente e não desaparece.
- Prende-se automaticamente à cerca mais próxima.
- Permanece parado enquanto está preso.
- É resgatado com o Laço Forte.
- Só entrega a recompensa uma vez.

Ao usar o Laço Forte, o mod:

1. Remove o estado de cativo.
2. Marca o elefante como resgatado.
3. Concede **“Liberdade para os Gigantes”**.
4. Entrega o Apito do Protetor.
5. Exibe uma mensagem de resgate.

Comandos de desenvolvimento:

```mcfunction
/tag @e[type=wildlegacy:elephant,sort=nearest,limit=1] add wildlegacy_circus_captive
/data merge entity @e[type=wildlegacy:elephant,sort=nearest,limit=1] {PersistenceRequired:1b}
/advancement revoke @s only wildlegacy:rescue_elephant
```

## Apito do Protetor

O Apito do Protetor é uma recompensa rara sem receita.

Ao usar:

- Procura em um raio de 48 blocos.
- Afeta somente elefantes domesticados do jogador.
- Faz os elefantes seguirem o dono durante 30 segundos.
- Possui 10 segundos de recarga.
- Informa se algum elefante ouviu o chamado.

## Inventário criativo

O **Emblema Wild Legacy** é o ícone da aba criativa e do progresso inicial do mod. Os itens abaixo aparecem na aba Wild Legacy e nas respectivas categorias do Minecraft.

- Ovo de Elefante: ovos geradores.
- Tapete, Laço Forte e Apito: ferramentas e utilidades.
- Couro e Marfim: ingredientes.
- Carne Crua e Assada: comidas e bebidas.

## Estrutura do projeto

```text
src/main/java/com/wildlegacy/
├── entity/                 Entidade, registro e IA
├── item/                   Itens e comportamentos
├── world/                  Biomas e geração natural
└── WildLegacy.java         Entrada principal do mod

src/main/resources/
├── assets/wildlegacy/      Texturas, modelos, animações e traduções
└── data/wildlegacy/        Receitas, loot, tags, conquistas e estruturas
```

## Escopo atual

A versão 1 é focada nos elefantes. Couro e marfim receberão receitas futuras. Novas versões poderão ampliar o ecossistema com outros animais, estruturas e interações.

## Licença

Você pode jogar, estudar e modificar o Wild Legacy em particular para uso pessoal e sem fins comerciais. Para divulgar, compartilhe o link oficial. Redistribuir o mod ou uma versão modificada, mesmo de graça, ou monetizá-lo exige autorização prévia por escrito. Consulte a [licença do Wild Legacy](LICENSE) e a [licença do template](TEMPLATE_LICENSE.txt).
