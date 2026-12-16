<p align="center"><img src="assets/icon.png" width="128" height="128" alt="Vanilla Gateway for NeoForge icon"></p>

<h1 align="center">Vanilla Gateway for NeoForge</h1>

<p align="center">Join trusted vanilla Minecraft servers and lobbies from a NeoForge 1.21.1 client.</p>

<p align="center">
  <a href="https://github.com/milkycloud-dev/vanilla-gateway-neoforge/actions/workflows/build.yml"><img src="https://github.com/milkycloud-dev/vanilla-gateway-neoforge/actions/workflows/build.yml/badge.svg" alt="Build"></a>
  <a href="../../releases"><img src="https://img.shields.io/github/v/release/milkycloud-dev/vanilla-gateway-neoforge?include_prereleases" alt="Release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-proprietary-lightgrey" alt="Proprietary license"></a>
</p>

<p align="center"><a href="#english">English</a> | <a href="#russian">Русский</a></p>

<a id="english"></a>

## English

Vanilla Gateway lets players keep their NeoForge modpack installed when connecting to an allowlisted vanilla server. It supports direct server connections and proxy networks that route players through a shared lobby. When a proxy switches the client to a modded backend, regular NeoForge negotiation resumes.

The mod adapts channel registration, registry IDs, entity metadata and recipe settings for vanilla servers. On vanilla login it also clears stale Better Combat 2.4.0 state that could consume sword clicks after a proxy switch.

### Installation

1. Use Minecraft 1.21.1, Java 21 and NeoForge 21.1.268. Download the JAR from [Releases](../../releases) and place it in the client's `mods/` directory.
2. Launch once, then add each trusted vanilla server or lobby as `host:port` in `config/vanilla-gateway-neoforge.txt`, one entry per line. For example, `survival.example.com:25565`. Add the destination too if a proxy transfers the player to a different vanilla address.
3. Restart the client and connect. Compatibility starts disabled until an endpoint is allowlisted.

Server operators can keep their existing setup. This mod runs on the client. Cross-version connections require server infrastructure that supports the client protocol, such as ViaVersion and ViaBackwards. Mods that require server-side gameplay features may have limited functionality on vanilla. Test server login, gameplay and any proxy transfers with your pack before a wider rollout.

GitHub Actions builds release JARs from version tags. Local build command is `./gradlew build` with JDK 21. See [LICENSE](LICENSE) for binary use and redistribution terms.

<a id="russian"></a>

## Русский

Vanilla Gateway позволяет заходить на доверенные ванильные серверы Minecraft с установленной сборкой NeoForge. Поддерживаются прямые подключения и сети с общим лобби. При переходе через прокси на модовый сервер возобновляется обычное согласование NeoForge.

Мод учитывает различия в регистрации каналов, идентификаторах реестров, метаданных сущностей и настройках книги рецептов. При входе на ванильный сервер он также сбрасывает оставшееся состояние Better Combat 2.4.0, которое могло блокировать удары мечом после переключения сервера через прокси.

### Установка

1. Используйте Minecraft 1.21.1, Java 21 и NeoForge 21.1.268. Скачайте JAR из раздела [Releases](../../releases) и поместите его в папку `mods/` клиента.
2. Запустите игру один раз. В файл `config/vanilla-gateway-neoforge.txt` добавьте адреса доверенных ванильных серверов и лобби в формате `хост:порт`, по одному на строку. Пример адреса `survival.example.com:25565`. Если прокси переносит игрока на другой ванильный адрес, добавьте его тоже.
3. Перезапустите клиент и подключитесь. Режим совместимости включается только для адресов из списка.

Мод работает на стороне клиента. Для подключения к серверу другой версии требуется поддержка протокола клиента на стороне сервера, например через ViaVersion и ViaBackwards. У модов, которым нужна серверная поддержка, часть функций на ванильном сервере может быть недоступна. Перед распространением проверьте вход на сервер, игровой процесс и переходы через прокси с вашей сборкой.

GitHub Actions собирает JAR по тегам версий. Для локальной сборки выполните `./gradlew build` с JDK 21. Условия использования и распространения указаны в [LICENSE](LICENSE).
