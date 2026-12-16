<p align="center"><img src="assets/icon.png" width="128" height="128" alt="Vanilla Gateway for NeoForge icon"></p>

<h1 align="center">Vanilla Gateway for NeoForge</h1>

<p align="center">Client-side Minecraft mod for joining trusted vanilla lobbies with NeoForge 1.21.1 modpacks.</p>

<p align="center">
  <a href="https://github.com/milkycloud-dev/vanilla-gateway-neoforge/actions/workflows/build.yml"><img src="https://github.com/milkycloud-dev/vanilla-gateway-neoforge/actions/workflows/build.yml/badge.svg" alt="Build"></a>
  <a href="../../releases"><img src="https://img.shields.io/github/v/release/milkycloud-dev/vanilla-gateway-neoforge?include_prereleases" alt="Release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-proprietary-lightgrey" alt="Proprietary license"></a>
</p>

<p align="center"><a href="#english">English</a> | <a href="#russian">Русский</a></p>

<a id="english"></a>

## English

Vanilla Gateway helps NeoForge clients join allowlisted vanilla lobbies and return to normal NeoForge negotiation when moving to a modded backend. It accommodates differences in channel registration, registry IDs, entity metadata and recipe settings. On vanilla login it also clears stale Better Combat 2.4.0 state that could consume sword clicks after a proxy switch.

### Installation

1. Use Minecraft 1.21.1, Java 21 and NeoForge 21.1.268. Download the JAR from [Releases](../../releases) and place it in the client's `mods/` directory.
2. Launch once, then add each trusted lobby as `host:port` in `config/vanilla-gateway-neoforge.txt`, one entry per line. For example, `lobby.example.com:25565`.
3. Restart the client and connect. Compatibility starts disabled until an endpoint is allowlisted.

This prerelease targets 1.21.1. Cross-version connections require server infrastructure that supports the client protocol, such as ViaVersion and ViaBackwards. Compatibility varies by modpack. Test lobby entry, transfer back to NeoForge and gameplay before a wider rollout.

GitHub Actions builds release JARs from version tags. Local build command is `./gradlew build` with JDK 21. See [LICENSE](LICENSE) for binary use and redistribution terms.

<a id="russian"></a>

## Русский

Vanilla Gateway позволяет клиенту NeoForge заходить в доверенные ванильные лобби и возобновлять обычное согласование NeoForge при переходе на модовый сервер. Мод учитывает различия в регистрации каналов, идентификаторах реестров, метаданных сущностей и настройках книги рецептов. При входе на ванильный сервер он также сбрасывает оставшееся состояние Better Combat 2.4.0, которое могло блокировать удары мечом после переключения сервера через прокси.

### Установка

1. Используйте Minecraft 1.21.1, Java 21 и NeoForge 21.1.268. Скачайте JAR из раздела [Releases](../../releases) и поместите его в папку `mods/` клиента.
2. Запустите игру один раз. В файл `config/vanilla-gateway-neoforge.txt` добавьте адреса доверенных лобби в формате `хост:порт`, по одному на строку. Пример адреса — `lobby.example.com:25565`.
3. Перезапустите клиент и подключитесь. Режим совместимости включается только для адресов из списка.

Предварительная версия рассчитана на Minecraft 1.21.1. Для подключения к серверу другой версии требуется поддержка протокола клиента на стороне сервера, например через ViaVersion и ViaBackwards. Совместимость зависит от сборки. Перед распространением проверьте вход в лобби, возврат на модовый сервер и игровой процесс.

GitHub Actions собирает JAR по тегам версий. Для локальной сборки выполните `./gradlew build` с JDK 21. Условия использования и распространения указаны в [LICENSE](LICENSE).
