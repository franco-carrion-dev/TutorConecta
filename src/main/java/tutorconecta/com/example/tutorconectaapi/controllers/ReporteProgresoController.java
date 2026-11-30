package tutorconecta.com.example.tutorconectaapi.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import tutorconecta.com.example.tutorconectaapi.dtos.ProgresoPorNivelDTO;
import tutorconecta.com.example.tutorconectaapi.dtos.MateriaCantidadDTO;

import tutorconecta.com.example.tutorconectaapi.dtos.ReporteProgresoRequestDTO;
import tutorconecta.com.example.tutorconectaapi.dtos.ReporteProgresoResponseDTO;
import tutorconecta.com.example.tutorconectaapi.components.EntityMapper;
import tutorconecta.com.example.tutorconectaapi.services.ReporteProgresoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/reportes-progreso")
@Tag(name = "Reportes de progreso")
public class ReporteProgresoController {
    private final ReporteProgresoService reporteProgresoService;
    private final EntityMapper mapper;

    public ReporteProgresoController(ReporteProgresoService reporteProgresoService, EntityMapper mapper) {
        this.reporteProgresoService = reporteProgresoService;
        this.mapper = mapper;
    }

    @PreAuthorize("hasAnyRole('TUTOR','ADMIN')")
    @PostMapping
    @Operation(summary = "Crear un reporte de progreso")
    public ResponseEntity<ReporteProgresoResponseDTO> crear(
            @Valid @RequestBody ReporteProgresoRequestDTO reporte) {
        ReporteProgresoResponseDTO creado = reporteProgresoService.crear(reporte);
        return ResponseEntity.created(
                URI.create("/api/reportes-progreso/" + creado.getIdReporte())).body(creado);
    }

    @GetMapping
    @Operation(summary = "Listar todos los reportes de progreso")
    public ResponseEntity<List<ReporteProgresoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(reporteProgresoService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar un reporte de progreso por ID")
    public ResponseEntity<ReporteProgresoResponseDTO> buscarPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(reporteProgresoService.buscarPorId(id));
        } catch (EntityNotFoundException exception) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/tutor/{idTutor}")
    @Operation(summary = "Listar reportes de progreso asociados a un tutor específico")
    public ResponseEntity<List<ReporteProgresoResponseDTO>> buscarPorTutorId(@PathVariable Long idTutor) {
        return ResponseEntity.ok(reporteProgresoService.findReportesByTutorId(idTutor)
                .stream().map(mapper::toReporteResponseDTO).toList());
    }

    @GetMapping("/estudiante/{idEstudiante}")
    @Operation(summary = "Listar reportes de progreso asociados a un estudiante específico")
    public ResponseEntity<List<ReporteProgresoResponseDTO>> buscarPorEstudianteId(@PathVariable Long idEstudiante) {
        return ResponseEntity.ok(reporteProgresoService.findReportesByEstudianteId(idEstudiante)
                .stream().map(mapper::toReporteResponseDTO).toList());
    }

    @PreAuthorize("hasAnyRole('TUTOR','ADMIN')")
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un reporte de progreso")
    public ResponseEntity<ReporteProgresoResponseDTO> actualizar(
            @PathVariable Long id, @Valid @RequestBody ReporteProgresoRequestDTO reporte) {
        try {
            return ResponseEntity.ok(reporteProgresoService.actualizar(id, reporte));
        } catch (EntityNotFoundException exception) {
            return ResponseEntity.notFound().build();
        }
    }

    @PreAuthorize("hasAnyRole('TUTOR','ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un reporte de progreso")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        try {
            reporteProgresoService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException exception) {
            return ResponseEntity.notFound().build();
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/reporte/por-nivel")
    @Operation(summary = "Reporte: cantidad de reportes por nivel de progreso")
    public ResponseEntity<List<ProgresoPorNivelDTO>> reportePorNivel() {
        return ResponseEntity.ok(reporteProgresoService.reportePorNivel());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/reporte/por-materia")
    @Operation(summary = "Reporte: cantidad de reportes de progreso por materia")
    public ResponseEntity<List<MateriaCantidadDTO>> reportePorMateria() {
        return ResponseEntity.ok(reporteProgresoService.reportePorMateria());
    }
}
