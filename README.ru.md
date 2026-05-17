# Alloy Forgery (форк под NeoForge 1.21.1)

Нативный NeoForge-форк Alloy Forgery **3.0.7** для **Minecraft 1.21.1**.

Форк основан на upstream NeoForge 3.0.7 и адаптирован под NeoForge 21.1.x без Sinytra Connector.

## Оригинальный репозиторий

Оригинал: [wisp-forest/alloy-forgery](https://github.com/wisp-forest/alloy-forgery)

## Что это за версия

- Minecraft: `1.21.1`
- Загрузчик: `NeoForge` (`21.1.x`)
- Линейка версии мода: `3.0.7`
- Зависимость в рантайме: `owo-lib` для NeoForge 1.21

## Что портировано и исправлено

- Адаптация API NeoForge/Minecraft с 1.21.4 на 1.21.1.
- Восстановлена загрузка определений контроллеров Alloy Forge на NeoForge 1.21.1.
- Исправлен тайминг регистрации блоков/предметов контроллеров в реестрах.
- Исправлена инъекция крафт-рецептов контроллеров и формат shaped key для 1.21.1.
- Исправлена совместимость декодирования рецептов (`inputs`) с форматом 1.21.1.
- Добавлена/починена интеграция JEI и EMI для рецептов Alloy Forge.
- Добавлен tooltip топлива в GUI кузницы (`текущее / максимум`).
- Обновлены кнопки вкладки creative (оставлена только кнопка GitHub форка).
- Добавлены совместимые item-модели контроллеров для 1.21.1.

Подробности: [`PORTING_NOTES.md`](./PORTING_NOTES.md).

## Как обновлять форк от upstream

Репозиторий подготовлен для регулярной синхронизации с оригиналом:

```bash
git remote -v
# origin   -> https://github.com/Henxed/Alloy-Forgery.git
# upstream -> https://github.com/wisp-forest/alloy-forgery.git

git fetch upstream
git checkout main
git merge upstream/main
# решить конфликты (обычно в common/neoforge портированных частях)
```

Рекомендуется:
- Держать фиксы 1.21.1 изолированными и описанными в `PORTING_NOTES.md`.
- После каждого merge из upstream запускать `./gradlew :neoforge:build` на Java 21.

## Сборка

Требуется Java 21:

```bash
./gradlew :neoforge:build
```

Готовый jar:

`neoforge/build/libs/alloy-forgery-neoforge-3.0.7+1.21.1.jar`

## GitHub Actions

- `build.yml`: CI-сборка на push/PR.
- `release.yml`: создаёт GitHub Release по тэгу и прикрепляет NeoForge jar.

Источник текста релиза:
- `RELEASE_NOTES.md` (EN + RU, редактируется перед созданием тэга).
