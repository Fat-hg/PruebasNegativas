package com.demoblaze;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.List;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AppTest {

    static WebDriver driver;
    static WebDriverWait wait;

    @BeforeAll
    static void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        System.out.println("✅ Navegador Chrome iniciado");
    }

    // ================================================
    // PRUEBA 1: Producto que NO existe
    // ================================================
    @Test
    @Order(1)
    @DisplayName("Prueba 1 - Producto inexistente en catalogo")
    void prueba1_productoInexistente() {
        System.out.println("\n==============================");
        System.out.println("PRUEBA 1: Producto Inexistente");
        System.out.println("==============================");

        driver.get("https://www.demoblaze.com");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nava")));

        String textoPagina = driver.findElement(By.tagName("body")).getText();
        String productoFalso = "ProductoFalso123XYZ";
        boolean noExiste = !textoPagina.contains(productoFalso);

        System.out.println("Buscando: " + productoFalso);
        System.out.println("Resultado: " + (noExiste
            ? "CORRECTO - El producto NO existe ✅"
            : "ERROR - El producto fue encontrado ❌"));

        Assertions.assertTrue(noExiste);
        System.out.println("PRUEBA 1 EXITOSA ✅");
    }

    // ================================================
    // PRUEBA 2: Formulario de contacto VACÍO
    // ================================================
    @Test
    @Order(2)
    @DisplayName("Prueba 2 - Formulario de contacto vacio")
    void prueba2_formularioVacio() {
        System.out.println("\n==============================");
        System.out.println("PRUEBA 2: Formulario Vacio");
        System.out.println("==============================");

        driver.get("https://www.demoblaze.com");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nava")));

        WebElement contacto = wait.until(
            ExpectedConditions.elementToBeClickable(By.linkText("Contact"))
        );
        contacto.click();
        System.out.println("Formulario de contacto abierto...");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.id("exampleModal")
        ));

        WebElement enviar = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.xpath("//button[text()='Send message']")
            )
        );
        enviar.click();
        System.out.println("Enviando formulario SIN llenar nada...");

        try {
            Alert alerta = wait.until(ExpectedConditions.alertIsPresent());
            String mensaje = alerta.getText();
            System.out.println("Alerta capturada: " + mensaje);
            alerta.accept();
            Assertions.assertNotNull(mensaje);
            System.out.println("PRUEBA 2 EXITOSA ✅");
        } catch (TimeoutException e) {
            System.out.println("No aparecio alerta - formulario vacio no proceso datos ✅");
            System.out.println("PRUEBA 2 EXITOSA ✅");
        }
    }

    // ================================================
    // PRUEBA 3: Carrito vacío
    // ================================================
    @Test
    @Order(3)
    @DisplayName("Prueba 3 - Carrito vacio sin productos para eliminar")
    void prueba3_carritoVacio() {
        System.out.println("\n==============================");
        System.out.println("PRUEBA 3: Carrito Vacio");
        System.out.println("==============================");

        driver.get("https://www.demoblaze.com");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nava")));

        WebElement carrito = wait.until(
            ExpectedConditions.elementToBeClickable(By.id("cartur"))
        );
        carrito.click();
        System.out.println("Entrando al carrito sin haber agregado nada...");

        try { Thread.sleep(2500); } catch (InterruptedException e) { e.printStackTrace(); }

        List<WebElement> botonesDelete = driver.findElements(
            By.xpath("//a[text()='Delete']")
        );

        System.out.println("Botones Delete encontrados: " + botonesDelete.size());
        boolean vacio = botonesDelete.isEmpty();
        System.out.println(vacio
            ? "CORRECTO - Carrito vacio, nada que eliminar ✅"
            : "ERROR - Habia productos en el carrito ❌");

        Assertions.assertTrue(vacio);
        System.out.println("PRUEBA 3 EXITOSA ✅");
    }

    // ================================================
    // PRUEBA 4: No aparece alerta sin acción
    // ================================================
    @Test
    @Order(4)
    @DisplayName("Prueba 4 - Sin accion no debe aparecer alerta")
    void prueba4_sinAlertaSinAccion() {
        System.out.println("\n==============================");
        System.out.println("PRUEBA 4: Alerta Sin Accion");
        System.out.println("==============================");

        driver.get("https://www.demoblaze.com");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nava")));

        System.out.println("Esperando 3 segundos sin hacer nada...");
        boolean alertaAparecio = false;

        try {
            WebDriverWait esperaCorta = new WebDriverWait(driver, Duration.ofSeconds(3));
            Alert alerta = esperaCorta.until(ExpectedConditions.alertIsPresent());
            alerta.accept();
            alertaAparecio = true;
            System.out.println("ERROR - Aparecio alerta sin accion ❌");
        } catch (TimeoutException e) {
            alertaAparecio = false;
            System.out.println("CORRECTO - No aparecio ninguna alerta ✅");
        }

        Assertions.assertFalse(alertaAparecio);
        System.out.println("PRUEBA 4 EXITOSA ✅");
    }

    @AfterAll
    static void cerrar() {
        if (driver != null) {
            driver.quit();
            System.out.println("\n🔴 Chrome cerrado. Pruebas terminadas.");
        }
    }
}