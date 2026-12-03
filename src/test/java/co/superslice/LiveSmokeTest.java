package co.superslice;

import static org.junit.jupiter.api.Assertions.*;

import co.superslice.types.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Runs only when SUPERSLICE_API_KEY and SUPERSLICE_BASE_URL are set. The slice stays queued: no worker runs locally. */
@EnabledIfEnvironmentVariable(named = "SUPERSLICE_API_KEY", matches = ".+")
@EnabledIfEnvironmentVariable(named = "SUPERSLICE_BASE_URL", matches = ".+")
class LiveSmokeTest {
    @Test void smoke() throws Exception {
        Superslice client = Superslice.builder().baseUrl(System.getenv("SUPERSLICE_BASE_URL")).build();

        List<Engine> engines = client.engines().list();
        assertFalse(engines.isEmpty());
        Engine bambu = engines.stream()
                .filter(e -> e.getSlicer().equals("bambu-studio") && e.getStatus().equals("active")).findFirst().orElseThrow();

        List<Printer> printers = client.engines().printers(bambu.getId());
        assertFalse(printers.isEmpty());
        Printer printer = printers.stream().filter(p -> p.getUnsupported() == null).findFirst().orElse(printers.get(0));

        SliceList page = client.slices().list(5, null);
        assertNotNull(page.getData());

        assertThrows(NotFoundException.class, () -> client.slices().get("job_does_not_exist"));

        // The org may allow only its default release; slice against that one with the printer's own defaults.
        String release = client.slicers().list().stream().filter(x -> x.getSlicer().equals("bambu-studio"))
                .findFirst().orElseThrow().getDefaultEngineRelease();
        Printer sp = client.engines().printers(release).stream()
                .filter(p -> p.getUnsupported() == null && p.getDefaultProcess() != null && p.getDefaultFilament() != null)
                .findFirst().orElseThrow();
        SliceParams.Builder b = SliceParams.builder().slicer("bambu-studio").printer(sp.getName())
                .process(sp.getDefaultProcess()).filament(sp.getDefaultFilament()).file(cube());
        if (sp.getPlateTypes() != null && !sp.getPlateTypes().isEmpty()) b.plateType(sp.getPlateTypes().get(0));
        Slice created = client.slices().create(b.build(), "java-smoke-" + System.nanoTime());
        assertNotNull(created.getId());

        Slice got = client.slices().get(created.getId());
        assertEquals(created.getId(), got.getId());
        assertEquals("cube.stl", got.getModel().getFilename());
        System.out.println("smoke: created " + got.getId() + " status=" + got.getStatus());
    }

    private static Path cube() {
        for (Path p : new Path[] {Paths.get("src/test/resources/cube.stl"), Paths.get("cube.stl")}) {
            if (Files.exists(p)) return p;
        }
        throw new IllegalStateException("cube.stl not found");
    }
}
