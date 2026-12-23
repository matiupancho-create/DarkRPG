# Dark RPG 1.0.0 (Minecraft 1.20.1, Forge 47.x)

**Estado: código sin compilar contra Forge ni probado dentro del juego.**

## Compilar el .jar
**Con GitHub (sin instalar nada):**
1. Creá un repositorio y subí el contenido de esta carpeta (incluida `.github`, que es oculta; si no sube,
   creá `.github/workflows/build.yml` con "Add file > Create new file" y pegá su contenido).
2. Pestaña **Actions** > ejecución `build` > descargá `darkrpg-jar` (un zip con el .jar).

**En tu PC:** instalá JDK 17 y Gradle 8.8, ejecutá `gradle build` en esta carpeta.
Resultado: `build/libs/darkrpg-1.20.1-1.0.0.jar`.

## Instalar
Forge 47.x para 1.20.1, y el .jar en `mods/` del cliente **y** del servidor. Hacé una copia de tu mundo antes.

## Controles
H: menú. R: Descarga arcana (nivel 5). V: Impulso (nivel 8). Segundo aliento es pasiva (nivel 10).

## Fórmulas
- XP para subir: `40 + 60 * nivel^1.7` (nivel máximo 100).
- XP por baja: `(10 + 5 * nivelEnemigo^1.1) * tipo * diferencia`; `tipo = raíz(vidaBase/20)` entre 0,5 y 5.
  `diferencia`: +10 % por nivel superior (máx. x2,5); completa hasta 2 niveles abajo; 0 desde 10 abajo.
  Una baja nunca da más que un nivel.
- Nivel de enemigo: `1 + distanciaHorizontal / 150`, máximo 100. Se fija al aparecer y se guarda.
- Enemigos, por nivel sobre 1: vida +6 %, daño +3,5 %, defensa +0,6, velocidad +0,2 % (máx. 15 %),
  resistencia al empuje +0,4 % (máx. 40 %).
- Reducción por defensa: `def / (def + 100)`, máximo 60 % (además de la armadura vanilla).
- Puntos: 3 por nivel (297 en total; llenar todo pediría 415, así que hay que especializarse).

| Atributo | Base | Por nivel | Por punto | Máx. puntos |
|---|---|---|---|---|
| Vida máxima | 20 | 0,2 | 1 | 30 |
| Defensa | 0 | 0,3 | 1,5 | 40 |
| Daño cuerpo a cuerpo / a distancia | 100 % | 0,4 | 2 | 40 |
| Daño mágico | 100 % | 0,4 | 2,5 | 40 |
| Vel. de ataque / a distancia | 100 % | 0,1 | 1 | 30 |
| Vel. de movimiento | 100 % | 0,05 | 0,75 | 30 |
| Altura de salto | 100 % | 0,1 | 2 | 25 |
| Empuje | 100 % | 0,2 | 2 | 30 |
| Maná | 50 | 2 | 8 | 40 |
| Estamina | 100 | 1 | 6 | 40 |

Regeneración por segundo: maná `0,5 + 2 %` del máximo; estamina 8 % del máximo (espera 2 s tras usarla).
Opciones en `config/darkrpg-common.toml`.

## Implementado (pendiente de verificar en juego)
Niveles y XP, niveles de enemigos visibles y escalados, 12 atributos con efecto, reparto de puntos
validado en el servidor, maná y estamina con HUD, menú de 4 pestañas, 3 habilidades, persistencia
al morir y reconectar, sincronización cliente-servidor.

## Limitaciones conocidas
- Los enemigos escalan vida, daño, defensa, velocidad y resistencia al empuje, no los 12 atributos.
- La XP es solo para quien da el golpe final (o el dueño de la mascota). No se reparte en grupo.
- Las granjas de spawners dan XP normal (limitada por la diferencia de nivel).
- El daño mágico de otros mods solo se potencia si usan los tipos de daño mágico de vanilla.
- La velocidad a distancia afecta arcos, ballestas, tridentes y objetos de mods con esas animaciones.
- El nivel se ve a menos de 24 bloques y con línea de visión.
- Cambiar la configuración no renivela enemigos que ya existen.
- No hay comandos de administración ni reinicio de puntos.

## Cómo ampliar
Atributos en `balance/Stat.java`, fórmulas en `balance/Balance.java`, habilidades en `skill/`.
Un atributo o habilidad nueva necesita además su efecto y ajustar el diseño del menú.
Fuente MedievalSharp bajo licencia SIL OFL (incluida).
