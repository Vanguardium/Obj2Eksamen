package no.usn.objekt2eksamen.model.tester;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import no.usn.objekt2eksamen.frontend.MainApplication;
import no.usn.objekt2eksamen.frontend.socket.Klient;
import no.usn.objekt2eksamen.controller.TesterSokController;
import no.usn.objekt2eksamen.model.SideBehandler;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class TesterSok implements SideBehandler, KlientAware {
    private Parent view;
    private Klient klient;

    public TesterSok() {
        initializeServerConnection();
        initializeView();
    }

    // Get shared client instance from MainApplication
    private void initializeServerConnection() {
        klient = MainApplication.getKlient();
        
        if (klient == null) {
            System.err.println("Failed to get Klient instance from MainApplication");
        }
    }

    @Override
    public void setKlient(Klient klient) {
        this.klient = klient;
    }

    // Initialize view for search functionality
    private void initializeView() {
        try {
            String fxmlPath = "/no/usn/objekt2eksamen/frontend/view/testersok-view.fxml";

            if (getClass().getResource(fxmlPath) == null) {
                throw new IOException("FXML file not found: " + fxmlPath);
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            view = loader.load();

            TesterSokController controller = loader.getController();
            if (controller != null) {
                controller.setModel(this);
                
                // Also pass client to controller if it needs it
                if (controller instanceof KlientAware) {
                    ((KlientAware) controller).setKlient(klient);
                }
            } else {
                throw new IOException("No controller was found in the FXML file");
            }

        } catch (IOException e) {
            e.printStackTrace();
            BorderPane fallbackView = new BorderPane();
            Label errorLabel = new Label("Error loading søk view: " + e.getMessage());
            fallbackView.setCenter(errorLabel);
            view = fallbackView;
        }
    }

    // Get statuses using Klient's high-level method
    public List<Object> getStatuses() {
        try {
            if (klient != null) {
                return new ArrayList<>(klient.hentAlleStatuser());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    // Get categories using Klient's high-level method
    public List<Object> getKategorier() {
        try {
            if (klient != null) {
                return new ArrayList<>(klient.hentAlleKategorier());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    // Get priorities - using client-side hard-coded values as these are constants
    public List<String> getPrioriteter() {
        List<String> prioriteter = new ArrayList<>();
        prioriteter.add("HØY");
        prioriteter.add("MEDIUM");
        prioriteter.add("LAV");
        return prioriteter;
    }

    // Search cases with criteria using Klient's high-level search method
    public List<Object> searchSaker(String reporter, Object status,
                                  Object kategori, String prioritet,
                                  LocalDate fromDate, LocalDate toDate) {
        try {
            // Create search parameters map
            Map<String, Object> searchParams = new HashMap<>();
            
            if (reporter != null && !reporter.isEmpty()) {
                searchParams.put("reporter", reporter);
            }
            
            if (status != null) {
                // Extract status ID using reflection to avoid direct class reference
                int statusId = extractId(status, "getStatusId");
                List<Integer> statusIds = new ArrayList<>();
                statusIds.add(statusId);
                searchParams.put("statusIds", statusIds);
            }
            
            if (kategori != null) {
                // Extract category ID using reflection
                int kategoriId = extractId(kategori, "getKategoriId");
                List<Integer> kategoriIds = new ArrayList<>();
                kategoriIds.add(kategoriId);
                searchParams.put("kategoriIds", kategoriIds);
            }
            
            if (prioritet != null && !prioritet.isEmpty()) {
                searchParams.put("prioritet", prioritet);
            }
            
            LocalDateTime fromDateTime = fromDate != null ? 
                LocalDateTime.of(fromDate, LocalTime.MIDNIGHT) : null;
            
            LocalDateTime toDateTime = toDate != null ? 
                LocalDateTime.of(toDate, LocalTime.MAX) : null;
            
            searchParams.put("fromDate", fromDateTime);
            searchParams.put("toDate", toDateTime);

            // Use Klient's search method
            return new ArrayList<Object>(klient.søkSaker((no.usn.objekt2eksamen.common.modell.SøkeParams) createSearchParams(searchParams)));
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Create a SøkeParams object using reflection to avoid direct class reference
    private Object createSearchParams(Map<String, Object> params) throws Exception {
        // Create a generic object for search parameters
        Object searchParams = Class.forName("no.usn.objekt2eksamen.common.modell.SøkeParams")
                                   .getDeclaredConstructor().newInstance();
        
        // Set properties using reflection
        if (params.containsKey("reporter")) {
            invokeMethod(searchParams, "setReporter", params.get("reporter"));
        }
        
        if (params.containsKey("statusIds")) {
            invokeMethod(searchParams, "setStatus", params.get("statusIds"));
        }
        
        if (params.containsKey("kategoriIds")) {
            invokeMethod(searchParams, "setKategorier", params.get("kategoriIds"));
        }
        
        if (params.containsKey("prioritet")) {
            // Create enum value from string
            String prioritet = (String) params.get("prioritet");
            Class<?> prioritetClass = Class.forName("no.usn.objekt2eksamen.common.modell.Sak$Prioritet");
            Object prioritetEnum = Enum.valueOf((Class<Enum>) prioritetClass, prioritet);
            
            List<Object> prioriteter = new ArrayList<>();
            prioriteter.add(prioritetEnum);
            invokeMethod(searchParams, "setPriotriteter", prioriteter);
        }
        
        if (params.containsKey("fromDate")) {
            invokeMethod(searchParams, "setOpprettetStart", params.get("fromDate"));
        }
        
        if (params.containsKey("toDate")) {
            invokeMethod(searchParams, "setOpprettetSlutt", params.get("toDate"));
        }
        
        return searchParams;
    }
    
    // Helper method for extracting ID from status or category using reflection
    private int extractId(Object obj, String getterMethod) {
        try {
            return (int) obj.getClass().getMethod(getterMethod).invoke(obj);
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }
    
    // Helper method for invoking setter methods using reflection
    private void invokeMethod(Object obj, String methodName, Object arg) {
        try {
            for (java.lang.reflect.Method method : obj.getClass().getMethods()) {
                if (method.getName().equals(methodName) && method.getParameterCount() == 1) {
                    method.invoke(obj, arg);
                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Object> searchSaker(String searchTerm) {
        return searchSaker(searchTerm, null, null, null, null, null);
    }

    @Override
    public Parent getView() {
        return view;
    }

    // No need to close the client since it's managed by MainApplication
    public void close() {
        // Do nothing - MainApplication will handle client lifecycle
    }
}

// Define KlientAware interface if not already defined elsewhere
interface KlientAware {
    void setKlient(Klient klient);
}
