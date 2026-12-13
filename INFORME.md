UNIVERSIDAD NACIONAL AUTÓNOMA DE HONDURAS

Programación Orientada a Objetos

OUTBREAK: ZONA CERO

Informe del proyecto de videojuego 2D · Versión 7

Sobrevivir no significa que la guerra haya terminado.

Estudiante: Natan Lagos

Catedrático: Ing. Erick Vladimir Reyes Marín

Primer período 2026

Fecha de entrega: 12/12/2026


Outbreak: Zona Cero

1. Introducción

Outbreak: Zona Cero es un videojuego bidimensional de acción y supervivencia desarrollado en Java. Presenta una perspectiva superior, desplazamiento vertical y cuatro escenarios de dificultad progresiva. El jugador controla a Jared, un soldado que debe atravesar una ciudad afectada por una infección desconocida hasta alcanzar un punto de extracción militar.

2. Justificación

El desarrollo de un videojuego permite integrar lógica computacional, estructuras de control, clases, objetos, herencia, colecciones, interfaces gráficas y manejo de archivos. La temática de supervivencia exige administrar recursos y seleccionar rutas alternativas.

3. Objetivos

Objetivo general

Desarrollar un videojuego 2D en Java aplicando los principios de programación orientada a objetos, con combate, supervivencia, desplazamiento vertical y dificultad progresiva.

Objetivos específicos

Representar los elementos mediante clases y relaciones de herencia.

Diseñar escenarios mediante Tile Maps.

Gestionar enemigos, proyectiles, obstáculos y suministros mediante colecciones.

Implementar detección de colisiones y rutas alternativas.

Incorporar cuatro niveles y almacenar las diez mejores puntuaciones.

Eliminar objetos que abandonen el área visible cuando corresponda.


Outbreak: Zona Cero  |

4. Historia del videojuego

En 2029, Blackridge se convierte en el epicentro de una emergencia sanitaria sin precedentes. Los primeros pacientes registrados en el hospital central presentan fiebre extrema, deterioro cognitivo y comportamientos violentos. El origen del virus permanece desconocido.

En pocos días, los servicios de emergencia quedan desbordados. Las autoridades establecen un perímetro de cuarentena y despliegan unidades militares, pero las comunicaciones fallan, los hospitales colapsan y las fuerzas de seguridad pierden el control. Blackridge es declarada Zona Cero.

Jared, cabo de infantería de 29 años, pierde contacto con su unidad durante las operaciones de contención. Sin apoyo y con munición limitada, recibe una transmisión intermitente que anuncia una última extracción por helicóptero al norte de la ciudad. Para alcanzarla debe atravesar un barrio devastado, el hospital central y una instalación militar comprometida.

Durante los primeros días de la crisis, una división militar había iniciado el Proyecto CERBERUS para investigar las mutaciones de los infectados. Uno de los sujetos experimentales sobrevivió y escapó. Su existencia no explica el origen del virus, sino las consecuencias de intentar controlar una amenaza desconocida.

Desenlace narrativo

Tras derrotar al Sujeto 07, Jared consigue abordar el helicóptero. Mientras observa la ciudad desde el aire, una transmisión de Comando Central confirma nuevos focos de infección fuera de la cuarentena y la pérdida de comunicación con otras ciudades. Jared comprende que ha sobrevivido a Blackridge, pero el mundo apenas comienza a caer.

Este desenlace forma parte de la trama propuesta; no implica que exista una cinemática o diálogo de radio implementado.


Outbreak: Zona Cero  |

5. Escenarios y personajes

Capítulo I — Ciudad abandonada

Barrio residencial devastado por la evacuación fallida. Jared debe sortear barricadas e infectados para llegar al hospital.

Capítulo II — Colapso sanitario

El hospital central fue uno de los primeros focos registrados. Jared atraviesa sus instalaciones y enfrenta amenazas más resistentes.

Capítulo III — Operación fallida

La base militar alberga las consecuencias del Proyecto CERBERUS. La concentración de infectados aumenta.

Capítulo IV — Última extracción

En el helipuerto, Jared debe derrotar al Sujeto 07 para alcanzar la extracción.

Personajes

Jared: Soldado disciplinado y perseverante; depende de la munición y los suministros disponibles.

Walker: Infectado común, lento y persistente.

Runner: Infectado veloz que exige reacciones rápidas.

Brute: Infectado pesado de mayor resistencia.

Sujeto 07: Jefe final, experimento militar de resistencia extrema; en el código se representa mediante ZombieJefe.


Outbreak: Zona Cero  |

6. Diseño y programación

Los cuatro escenarios utilizan matrices de 30 filas por 20 columnas y tiles de 50 píxeles. El Canvas permite representar los elementos gráficos. El desplazamiento vertical sigue el avance del jugador, sin retroceso de la cámara. Los controles son WASD y Enter para disparar hacia arriba.

Organización de clases

JugadorAnimado: Movimiento y representación del protagonista.

EnemigoAnimado: Base de Walker, Runner y Brute; ZombieJefe deriva de Brute.

Item: Base de Botiquin, Suministro y MunicionRapida.

Disparo: Representación y actualización de proyectiles.

Tile, Mapa, FabricaMapas y GestorMapas: Representación, construcción y gestión de escenarios.

GestorColisiones y GestorObstaculos: Consultas geométricas y administración de obstáculos aleatorios.

Colecciones y ciclo de juego

ArrayList permite administrar entidades y HashMap almacenar imágenes. AnimationTimer ejecuta el ciclo de actualización y dibujo. El archivo puntajes.txt conserva los diez mejores resultados.

Obstáculos y proyectiles

La V7 incorpora dos, tres, cuatro y cinco filas adicionales de barricadas respectivamente. Las aberturas obligan a elegir rutas laterales. Las colisiones con obstáculos son letales. Los proyectiles se desactivan al salir completamente de la cámara y se eliminan de la colección.


Outbreak: Zona Cero

7. Recursos y pruebas

Recursos: Java, JavaFX, Visual Studio Code, Apache Maven, imágenes PNG y archivos de texto. Los atlas gráficos y el código recibieron asistencia de inteligencia artificial. Debe confirmarse con el docente que la asistencia y los recursos empleados sean compatibles con las restricciones de autoría y uso del proyecto base.

Pruebas de funcionamiento

El registro incluido en la V7 informa que se comprobó la conectividad ascendente de los cuatro mapas. La ejecución completa y el equilibrio de la dificultad permanecen pendientes de confirmación.

Compilación y ejecución completa: cheque

Finalización de los cuatro niveles: leque

Eliminación de proyectiles fuera de pantalla: panqueque

Persistencia de puntuaciones: muy top

8. Conclusiones

La organización mediante clases facilita representar los elementos del videojuego y ampliar sus características. La integración del desplazamiento, el combate y las colisiones exige planificar las rutas y equilibrar la dificultad para que los niveles puedan completarse.

el reto mas dificl fue la organizacion del mapa ya que tenia que ser acorde a los png que habia generado concorde a la historia ya que en un principio me cosoto entender un poco la clase tile pero luego fue mucho mas sencillo saber qu etipo de imagen necesitaba y donde colocar cada imagen.

9. Referencias

Reyes Marín, E. V. (2026). Definición Proyecto Programación Orientada a Objetos. Lineamientos de la asignatura.

Outbreak: Zona Cero, V7. Código fuente, INFORME_BORRADOR.md y README_V7.txt.

Completar las referencias de recursos gráficos externos y anexar capturas propias del juego.

Outbreak: Zona Cero  |