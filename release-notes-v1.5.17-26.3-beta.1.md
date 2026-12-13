# Borya — Minecraft 26.3 Fabric Beta 1

## English

Unofficial Fabric port of McFriend Remake 1.5.17 for Minecraft 26.3.

### In this beta

- Borya companion gameplay, dialogue, inventory, and skill progression ported to Minecraft 26.3.
- Full-screen vanilla camera replaces the original offscreen camera.
- Multiplayer ownership, skill purchases, and language selection have port-specific handling.
- No embedded LLM credential is shipped; remote AI dialogue uses player-supplied configuration.

### Testing and limitations

No provider URL or API credential is bundled. Configure your own MCFRIEND_LLM_URL and MCFRIEND_API_KEY to use remote AI replies.

Manual testing has been reported in single-player, a modpack, and a two-player session. Multiplayer support is experimental and modpack compatibility testing is limited. The vanilla camera requires Borya to be within normal client entity-tracking range; remote chunk or entity streaming is not provided.

This is an unofficial beta based on McFriend Remake 1.5.17. Read LICENSE and docs/AUTHOR_PERMISSION.md. Do not sell or monetize the mod.

## Русский

Неофициальный порт McFriend Remake 1.5.17 для Fabric и Minecraft 26.3.

### В этой бете

- Игровые механики спутника Бори, диалоги, инвентарь и развитие навыков перенесены на Minecraft 26.3.
- Полноэкранная ванильная камера заменила прежний внеэкранный рендеринг.
- Для мультиплеера отдельно обработаны владение Борей, покупка навыков и выбор языка.
- В сборке нет встроенного ключа LLM; для удалённых диалогов с ИИ используются настройки игрока.

### Тестирование и ограничения

Адрес провайдера и API-ключ не включены. Для удалённых ответов ИИ задайте собственные MCFRIEND_LLM_URL и MCFRIEND_API_KEY.

Сообщалось о ручном тестировании в одиночной игре, модпаке и с двумя игроками. Мультиплеер экспериментальный, а совместимость с модпаками проверена ограниченно. Ванильная камера работает, только пока клиент отслеживает Борю в обычной дистанции; удалённая загрузка сущностей и чанков не поддерживается.

Это неофициальная бета на основе McFriend Remake 1.5.17. Прочитайте LICENSE и docs/AUTHOR_PERMISSION.md. Не продавайте мод и не монетизируйте его.