SISTEMA DE ADMINISTRACIÓN DE ESTUDIANTES
Proyecto escolar con Java 23, Maven y JavaFX 23.0.1.

1. REQUISITOS
- JDK 23 instalado.
- Apache NetBeans con soporte para Maven.
- Scene Builder instalado (para editar las pantallas FXML).
- Internet la primera vez para que Maven descargue JavaFX.

2. ABRIR EL PROYECTO
1) Descomprime el ZIP.
2) Abre NetBeans.
3) Selecciona File > Open Project.
4) Selecciona la carpeta que contiene pom.xml.
5) Espera a que Maven descargue las dependencias.
6) Ejecuta el proyecto. También se puede ejecutar desde Maven con: javafx:run.

3. PANTALLAS DE LA APLICACIÓN
- Principal.fxml: menú principal y espacio donde se cargan las páginas.
- Inicio.fxml: resumen de estudiantes, promedio y grupos.
- Registro.fxml: alta de estudiantes.
- Administracion.fxml: consulta, búsqueda, edición, eliminación y ordenamiento.
- Grupos.fxml: creación de grupos, asignación de estudiantes y recorridos del grafo.
- Reportes.fxml: promedio, aprobados, reprobados, mejor calificación e historial.

4. ESTRUCTURAS Y ALGORITMOS INCLUIDOS
Estructuras lineales:
- Lista observable de estudiantes para mostrar y actualizar los registros.
- Pila de acciones para conservar el último movimiento realizado.
- Cola para procesar las solicitudes de registro.

Grafos:
- Grafo no dirigido que conecta a los estudiantes que pertenecen al mismo grupo.
- Recorridos BFS y DFS.
- Búsqueda de componentes conectadas.

Árboles:
- Árbol binario de búsqueda (ABB) por matrícula, con recorridos preorden, inorden y postorden.
- Árbol AVL para búsqueda balanceada por matrícula.
- Montículo máximo para obtener al estudiante con la calificación más alta.

Ordenamiento y búsqueda:
- Burbuja, QuickSort y Merge Sort.
- Búsqueda lineal, binaria, por ABB y por AVL.

5. LIBRERÍAS
Las dependencias de JavaFX están declaradas en pom.xml:
- org.openjfx:javafx-controls:23.0.1
- org.openjfx:javafx-fxml:23.0.1

Maven descarga los JAR de JavaFX automáticamente. Los algoritmos y estructuras del proyecto están implementados en sus propias clases Java, por lo que no necesitan agregar un JAR externo de estructuras de datos para ejecutar esta versión.

6. ABRIR LAS PANTALLAS EN SCENE BUILDER
Los FXML están en src/main/resources/vistas. En NetBeans, haz clic derecho sobre un archivo FXML y selecciona Open (o Open in Scene Builder, si aparece). También puedes abrir Scene Builder y elegir File > Open.

No cambies los nombres fx:id ni fx:controller sin actualizar el controlador Java correspondiente.

7. GUARDADO DE INFORMACIÓN
Los estudiantes y grupos se guardan automáticamente en el equipo, en la carpeta del usuario:
SistemaAdministracionEstudiantes/estudiantes.dat
SistemaAdministracionEstudiantes/grupos.dat
No es necesario crear una base de datos para esta versión.

8. PAQUETE JAVA
Se conserva el nombre del paquete del proyecto base:
com.mycompany.sistema_administracion_etudiantes
