> **Source-Available Portfolio (All Rights Reserved)** — Source code is publicly visible solely for technical portfolio review and authorship verification (milkydev.xyz / Inflexus.world). Copying, compiling for deployment, running on third-party servers, redistribution, and AI/LLM-assisted adaptation are prohibited. [Full terms](https://inflexus.world/abuse).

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

<a id="russian"></a>

## Русский

Vanilla Gateway позволяет заходить на доверенные ванильные серверы Minecraft с установленной сборкой NeoForge. Поддерживаются прямые подключения и сети с общим лобби. При переходе через прокси на модовый сервер возобновляется обычное согласование NeoForge.

Мод учитывает различия в регистрации каналов, идентификаторах реестров, метаданных сущностей и настройках книги рецептов. При входе на ванильный сервер он также сбрасывает оставшееся состояние Better Combat 2.4.0, которое могло блокировать удары мечом после переключения сервера через прокси.
