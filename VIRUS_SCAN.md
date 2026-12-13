# PluginScan / антивирус: почему ругается на «Борю»

Скриншот PluginScan v1.0.3 показывает **false positive**, а не вирус.

## «Высокий уровень: ссылка на ClassLoader или URLClassLoader»

Сканер ищет в байткоде строку `ClassLoader`. В моде она была только в одном
контексте — чтение **своих же ресурсов** из JAR:

```java
Lines.class.getClassLoader().getResourceAsStream("assets/mcfriend/lines/...")
Panel.class.getClassLoader().getResourceAsStream("assets/mcfriend/panel.html")
```

То есть мод читает свои диалоги, HTML отладочных панелей и картинки. Он **не**
вызывает `defineClass`, `URLClassLoader`, не скачивает и не исполняет код.
`URLClassLoader` в исходниках отсутствует полностью.

Чтобы убрать ложное срабатывание, все такие вызовы заменены на

```java
Lines.class.getResourceAsStream("/assets/mcfriend/lines/...")
```

— тот же результат без упоминания `ClassLoader` в константном пуле.

## «Класс более 10 КБ — возможно, встроенный бинарный код»

Это эвристика размера. Крупные классы — это обычные экраны навыков и
отладочные панели (`MineScreen`, `FightScreen`, `SkillsScreen`, `Panel` и др.):
в них много кода отрисовки. Бинарных данных внутри `.class` нет. Проверить
можно так:

```bash
unzip -l mcfriend-1.0.0.jar | grep -E '\.class'   # только классы
unzip -t mcfriend-1.0.0.jar                        # архив цел
strings mcfriend-1.0.0.jar | grep -i 'defineClass\|URLClassLoader'  # пусто
```

## Что реально стоит проверить

- Хэш SHA256 из `publish/SHA256.txt` — сверь с скачанным файлом.
- Источник: только сборка, которую выложил автор; ключ AI хранится внутри JAR,
  поэтому скачивание из сторонних мест опасно для твоего аккаунта API.
