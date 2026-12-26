# Camera Follower Training (Fabric 1.21.4)

Клиентский учебный мод для PojavLauncher / Minecraft 1.21.4.

## Что делает
- R включает/выключает учебный расчёт.
- Находит ближайшего другого игрока в заданном радиусе.
- Вычисляет yaw/pitch, shortest-angle yaw delta, сглаженный шаг, deadzone и задержку.
- Пишет расчёт в консоль.

**Важно:** мод намеренно только вычисляет и логирует план углов. Он не меняет yaw/pitch игрока и не управляет камерой.

## Сборка
Нужен JDK 21 и доступ к репозиториям Gradle/Fabric при первой сборке:

```bash
./gradlew build
```

Windows:

```bat
gradlew.bat build
```

Результат: `build/libs/camera-follower-1.0.0.jar`

## Установка
Скопируйте JAR в `mods` экземпляра Fabric 1.21.4 в PojavLauncher. Убедитесь, что установлен Fabric API для 1.21.4.
