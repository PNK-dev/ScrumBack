package pe.edu.pe.mspracticas.events;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pe.edu.pe.mspracticas.service.EmpresaSyncService;
import pe.edu.pe.mspracticas.service.SelectionWorkflowService;

@Component
public class EmpresaListener {

    private final EmpresaSyncService syncService;
    private final SelectionWorkflowService selectionWorkflowService;

    public EmpresaListener(EmpresaSyncService syncService,
                           SelectionWorkflowService selectionWorkflowService) {
        this.syncService = syncService;
        this.selectionWorkflowService = selectionWorkflowService;
    }

    @KafkaListener(topics = {"empresa.events", "empresa.selected"}, groupId = "ms-practicas")
    public void onEmpresaEvent(EmpresaEvent event) {
        if (event == null || event.getRuc() == null) return;
        String type = event.getEventType();
        if ("EMPRESA_DELETED".equalsIgnoreCase(type)) {
            syncService.deleteByRuc(event.getRuc());
        } else {
            // EMPRESA_CREATED, EMPRESA_UPDATED, EMPRESA_SELECTED
            syncService.upsertFromEvent(event);
            if ("EMPRESA_SELECTED".equalsIgnoreCase(type)) {
                try {
                    selectionWorkflowService.onEmpresaSelected(event);
                } catch (IllegalStateException ex) {
                    // No reintentar ni bloquear el consumidor si ya existe una práctica activa
                    // Registrar y continuar
                    System.out.println("[WARN] Selección ignorada: " + ex.getMessage());
                }
            }
        }
    }
}
