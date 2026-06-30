# Reflexión

**¿Qué cambió en tu forma de "dar por terminado" el código cuando el veredicto lo decidió un gate determinista en vez de tu propio criterio?**

La verdad, antes "terminado" para mí era más una sensación que otra cosa: corría los tests, veían en verde, el código se veía ordenado, y ya, lo daba por bueno. Cuando empecé a usar el gate me di cuenta de que eso no alcanza. El gate no te pregunta "¿tú crees que está bien?", te pide evidencia: que cada requisito del spec tenga un test que lo respalde, con archivo y línea, no un "yo creo que sí funciona". Al principio se sintió un poco incómodo porque varias veces pensé "esto ya está" y el gate me mostraba que en realidad me faltaba cubrir un caso o que había algo medio descuidado (como la consola de H2 abierta) que yo ni había considerado porque "totalmente, es solo en local". Aprendí que mi criterio solo, sin nada que lo cuestione, tiende a ser generoso conmigo mismo.

**¿Qué pilar te costó más dejar en verde —pruebas, seguridad o criterios—, y por qué?**

Sin duda seguridad. Las pruebas y los criterios de aceptación los puedo controlar bastante: si falta un caso, escribo el test, si falta cumplir un requisito, ajusto el código y ya. Pero seguridad es distinto, son cosas que no se ven "rotas" a simple vista. Por ejemplo lo de la consola H2 sin autenticación: el proyecto compila, los tests pasan, todo se ve perfecto, pero quedó expuesto un endpoint sin login. Como dev junior uno tiende a pensar "esto es config de desarrollo, no importa", y ese es justo el tipo de cosa que se cuela a producción si nadie la marca. El gate fue el que me obligó a no dejarlo pasar de agache y anotarlo como pendiente a revisar.

**¿Para qué te serviría un gate de Definition of Done (y el escaneo automático de seguridad vía MCP) en tu equipo real?**

Yo creo que me ayudaría muchísimo. Por un lado, el gate de DoD me quita la presión de "tener que convencer" al reviewer de que mi código está listo con puras palabras: ya queda la evidencia ahí, cumple o no cumple, y eso también me ayuda a aprender qué significa realmente "terminar" una tarea bien, no solo que compile. Y el escaneo de seguridad automático lo veo como una red de seguridad para cuando a uno se le escapan cosas por inexperiencia, como el tema del H2 console. En vez de que ese error llegue a producción y lo descubra alguien más senior (o peor, en un incidente real), el sistema lo atrapa antes y me da la oportunidad de corregirlo yo mismo. Básicamente es como tener a alguien revisando lo que a mí se me puede pasar por falta de experiencia.
