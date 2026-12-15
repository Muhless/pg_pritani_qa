package id.pritani.e2e.base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public abstract class BaseTest {

    /** Timeout halaman dimuat; tanpa ini Chrome bisa menunggu sampai 300 detik. */
    private static final Duration PAGE_LOAD_TIMEOUT = Duration.ofSeconds(30);

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void bukaBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1440,900");
        // Font eksternal tidak dibutuhkan test; arahkan ke localhost agar gagal
        // cepat alih-alih menahan event "load" bila jaringan bermasalah.
        options.addArguments(
                "--host-resolver-rules=MAP fonts.googleapis.com 127.0.0.1, MAP fonts.gstatic.com 127.0.0.1");

        Optional<CachedBrowser> cached = cachedBrowser();
        cached.ifPresent(browser -> options.setBinary(browser.chrome().toFile()));

        ChromeDriverService service = cached
                .map(browser -> serviceFor(browser.driver()))
                .orElseGet(ChromeDriverService::createDefaultService);

        driver = new ChromeDriver(service, options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(PAGE_LOAD_TIMEOUT);
    }

    @AfterMethod(alwaysRun = true)
    public void tutupBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Memakai pasangan Chrome + chromedriver yang sudah ada di cache Selenium
     * (versi terbaru yang keduanya tersedia). Ini menghindari Selenium Manager
     * melakukan resolusi/unduh ulang di setiap test, yang bisa menggantung lama.
     * Bisa di-override lewat -Dchrome.binary=/path/to/chrome dan
     * -Dwebdriver.chrome.driver=/path/to/chromedriver (atau env CHROME_BINARY
     * dan CHROMEDRIVER).
     */
    private static Optional<CachedBrowser> cachedBrowser() {
        Optional<Path> chrome = configuredPath("chrome.binary", "CHROME_BINARY");
        Optional<Path> driver = configuredPath("webdriver.chrome.driver", "CHROMEDRIVER");

        if (chrome.isPresent() && driver.isPresent()) {
            return Optional.of(new CachedBrowser(chrome.get(), driver.get()));
        }

        return matchingCachedPair();
    }

    private static Optional<Path> configuredPath(String property, String environment) {
        String value = System.getProperty(property, System.getenv(environment));
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        Path path = Paths.get(value);
        return Files.isExecutable(path) ? Optional.of(path) : Optional.empty();
    }

    private static ChromeDriverService serviceFor(Path driverExecutable) {
        return new ChromeDriverService.Builder()
                .usingDriverExecutable(driverExecutable.toFile())
                .build();
    }

    private static Optional<CachedBrowser> matchingCachedPair() {
        Path cacheRoot = Paths.get(System.getProperty("user.home"), ".cache", "selenium");
        List<Path> chromes = cachedBinaries(cacheRoot.resolve("chrome"), "chrome");
        List<Path> drivers = cachedBinaries(cacheRoot.resolve("chromedriver"), "chromedriver");

        List<VersionedPath> driverVersions = drivers.stream()
                .map(path -> new VersionedPath(versionOf(path), path))
                .sorted(Comparator.comparing(VersionedPath::version, BaseTest::compareVersions).reversed())
                .toList();

        for (VersionedPath driver : driverVersions) {
            for (Path chrome : chromes) {
                if (driver.version().equals(versionOf(chrome))) {
                    return Optional.of(new CachedBrowser(chrome, driver.path()));
                }
            }
        }

        return Optional.empty();
    }

    private static String versionOf(Path executable) {
        return executable.getParent().getFileName().toString();
    }

    private static int compareVersions(String left, String right) {
        String[] leftParts = left.split("\\.");
        String[] rightParts = right.split("\\.");
        for (int i = 0; i < Math.min(leftParts.length, rightParts.length); i++) {
            int diff = Integer.compare(Integer.parseInt(leftParts[i]), Integer.parseInt(rightParts[i]));
            if (diff != 0) {
                return diff;
            }
        }
        return Integer.compare(leftParts.length, rightParts.length);
    }

    private static List<Path> cachedBinaries(Path cacheDirectory, String executable) {
        if (!Files.isDirectory(cacheDirectory)) {
            return List.of();
        }
        try (Stream<Path> paths = Files.walk(cacheDirectory, 4)) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().equals(executable))
                    .filter(Files::isExecutable)
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    private record CachedBrowser(Path chrome, Path driver) {
    }

    private record VersionedPath(String version, Path path) {
    }
}
