
package org.eddytucubal.controller;

import java.net.URL;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;
import org.eddytucubal.database.Conexion;
import org.eddytucubal.model.Cita;
import org.eddytucubal.model.Mascota;
import org.eddytucubal.model.Veterinario;
import org.eddytucubal.system.Main;
/**
 * FXML Controller class
 *
 * @author edy14
 */
public class CitaController implements Initializable {
    private Main principal;
    private ObservableList<Cita>listaCitas;
    private Cita cita;
    private Mascota mascotas;
    private Veterinario veterinarios;
    private enum EstadoFormulario{
        AGREGAR, EDITAR, ELIMINAR, NINGUNO;
    }
    EstadoFormulario estadoActual = EstadoFormulario.NINGUNO;
    
    private enum estadoBusqueda{
        BUSCAR, NINGUNO;
    }
    estadoBusqueda busquedaActual = estadoBusqueda.NINGUNO;
    
    @FXML private Button btnRegresar, btnAnterior, btnSiguiente, btnNuevo, btnEditar, btnEliminar, btnBuscar, btnRefrescar;
    @FXML private TableView<Cita> tablaCita;
    @FXML private TableColumn colIdCita, colFecha, colHora, colMotivo, colEstado, colIdMascota, colIdVeterinario ; 
    @FXML private TextField txtIdCita, txtMotivo, txtBusqueda;
    @FXML private DatePicker dpFechaCita, dpBuscar;
    @FXML private ComboBox<Mascota> cbxMascota;
    @FXML private ComboBox<Veterinario> cbxVeterinario;
    @FXML private RadioButton rbActiva, rbCancelada, rbFinalizada; 
    @FXML private  Spinner<LocalTime> spnHora; 

    public void setPrincipal(Main principal) {
        this.principal = principal;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColumnas();
        configuraraSpinner();
        cargarTablaCita();
        cargarMascotaComboBox();
        cargarVeterinarioComboBox();
        tablaCita.setOnMouseClicked(event -> cargarCitaFormulario());
        actualizarEstadoFormulario(false);
        
    }

    private void configurarColumnas() {
        colIdCita.setCellValueFactory(new PropertyValueFactory<Cita, Integer>("idCita"));
        colFecha.setCellValueFactory(new PropertyValueFactory<Cita, LocalDate>("fechaCita"));
        colHora.setCellValueFactory(new PropertyValueFactory<Cita, LocalTime>("horaCita"));
        colMotivo.setCellValueFactory(new PropertyValueFactory<Cita, String>("motivoCita"));
        colEstado.setCellValueFactory(new PropertyValueFactory<Cita, String>("estadoCita"));
        colIdMascota.setCellValueFactory(new PropertyValueFactory<>("idMascota"));
        colIdVeterinario.setCellValueFactory(new PropertyValueFactory<>("idVeterinario"));
    }

     private void configuraraSpinner(){
         DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

    LocalTime inicio = LocalTime.of(8, 0);   // 8:00 AM
    LocalTime fin = LocalTime.of(18, 0);     // 6:00 PM

    SpinnerValueFactory<LocalTime> valueFactory = new SpinnerValueFactory<LocalTime>() {
        private LocalTime valorActual = inicio;

        {
            setValue(valorActual);
        }

        @Override
        public void decrement(int steps) {
            for (int i = 0; i < steps; i++) {
                valorActual = valorActual.minusMinutes(30);
                if (valorActual.isBefore(inicio)) {
                    valorActual = fin;
                }
            }
            setValue(valorActual);
        }

        @Override
        public void increment(int steps) {
            for (int i = 0; i < steps; i++) {
                valorActual = valorActual.plusMinutes(30);
                if (valorActual.isAfter(fin)) {
                    valorActual = inicio;
                }
            }
            setValue(valorActual);
        }
    };

    spnHora.setValueFactory(valueFactory);

    // Mostrar formato HH:mm
    spnHora.getEditor().setTextFormatter(new TextFormatter<>(change -> {
        try {
            LocalTime.parse(change.getControlNewText(), formatter);
            return change;
        } catch (Exception e) {
            return null;
        }
    }));
    }
     
    private void cargarTablaCita() { 
        listaCitas = FXCollections.observableArrayList(listarCitas());
        tablaCita.setItems(listaCitas);
        tablaCita.getSelectionModel().selectFirst();
        cargarCitaFormulario();
    }
    
    public void cargarCitaFormulario() {
        Cita citaSeleccionada = tablaCita.getSelectionModel().getSelectedItem();
        if (citaSeleccionada != null) {
            txtIdCita.setText(String.valueOf(citaSeleccionada.getIdCita()));
            dpFechaCita.setValue(citaSeleccionada.getFechaCita());
            spnHora.getValueFactory().setValue(citaSeleccionada.getHoraCita());
            txtMotivo.setText(citaSeleccionada.getMotivoCita());
            // Mascota
            for (Mascota mascotas : cbxMascota.getItems()){
                if (mascotas.getIdMascota() == citaSeleccionada.getIdMascota()) {
                    cbxMascota.setValue(mascotas);
                    break; 
                }
            }
            // Veterinario
            for (Veterinario veterinarios : cbxVeterinario.getItems()){
                if (veterinarios.getId() == citaSeleccionada.getIdVeterinario()) {
                    cbxVeterinario.setValue(veterinarios);
                    break; 
                }
            }
            
            if (citaSeleccionada.getEstadoCita()== "Activa") {
                rbActiva.setSelected(true);
            } else if (citaSeleccionada.getEstadoCita() == "Cancelada"){
                rbCancelada.setSelected(true);
            } else {
                rbFinalizada.setSelected(true);
           }
        }
    }
    
    private void cargarMascotaComboBox(){
        ObservableList<Mascota> listarMascota = FXCollections.observableArrayList();
        try {
            CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{Call sp_listarMascotas()}");
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                listarMascota.add(new Mascota(
                    resultado.getInt("ID"),
                    resultado.getString("NOMBRE"),
                    resultado.getString("ESPECIE"),
                    resultado.getString("RAZA"),
                    resultado.getString("SEXO"),
                    resultado.getDate("FECHA DE NACIMIENTO").toLocalDate(),
                    resultado.getString("COLOR"),
                    resultado.getDouble("PESO ACTUAL (KG)"),
                    resultado.getInt("IdCliente" )));
            }
        } catch (SQLException e) {
            System.out.println("Erro al listar Mascota");
            e.printStackTrace();
        }
        cbxMascota.setItems(listarMascota);
    }
    
    private void cargarVeterinarioComboBox() {
        ObservableList<Veterinario> listarVeterinario = FXCollections.observableArrayList(); 
        try {
           CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{Call sp_listarVeterinarios()}");
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
               listarVeterinario.add(new Veterinario(
                         resultado.getInt(1),
                        resultado.getString(2),
                        resultado.getString(3),
                        resultado.getString(4),
                        resultado.getString(5),
                        resultado.getString(6),
                        resultado.getDate(7).toLocalDate(),
                        resultado.getString(8)));
            }
        } catch (SQLException e) {
            System.out.println("Error al cargar: ");
             e.printStackTrace();
        }
        cbxVeterinario.setItems(listarVeterinario);
    }
    
    private ArrayList<Cita> listarCitas() {
        ArrayList<Cita> citas = new ArrayList<>();
        try {
            Connection conexion = Conexion.getInstancia().getConexion();
            String sql = "{call sp_listarCitas()}";
            CallableStatement enunciado = conexion.prepareCall(sql);
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                citas.add(new Cita(
                    resultado.getInt("ID"),
                    resultado.getDate("FECHA CITA").toLocalDate(),
                    resultado.getTime("HORA CITA").toLocalTime(),
                    resultado.getString("MOTIVO"),
                    resultado.getString("ESTADO"),
                    resultado.getInt("IdMascota"),
                    resultado.getInt("IdVeterinario"))); 
            }
        } catch (SQLException e) {
            System.out.println("Error al listar citas: ");
            e.printStackTrace();
        }
        return citas;
    }
    
    private Cita cargarModeloCita() {
        // Operador ternario
        int codigoCita = txtIdCita.getText().isEmpty() ? 0 : Integer.parseInt(txtIdCita.getText());
        Mascota mascotaSeleccionada = cbxMascota.getValue();
        Veterinario veterinarioSeleccionado = cbxVeterinario.getValue();
        String estado = "";
        if (rbActiva.isSelected()) {
            estado = "Activa";
        } else if (rbCancelada.isSelected()) {
            estado = "Cancelada";
        } else if (rbFinalizada.isSelected()) {
            estado = "Finalizada";
        }
        
        return new Cita(codigoCita, dpFechaCita.getValue(),
            spnHora.getValue(), txtMotivo.getText(), estado, mascotaSeleccionada.getIdMascota(), 
                veterinarioSeleccionado.getId());
    }    
    
    
     public boolean existeCitaGuardar(LocalDate fechaCita, LocalTime horaCita) {
        for (Cita citas : listarCitas()) {
            if (citas.getFechaCita().equals(fechaCita) &&
                citas.getHoraCita().equals(horaCita)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean existeCitaEditar(LocalDate fechaCita, LocalTime horaCita, int codigoCita) {
        for (Cita citas : listarCitas()) {
            if (citas.getIdCita()!= codigoCita){
                if (citas.getFechaCita().equals(fechaCita) &&
                citas.getHoraCita().equals(horaCita)) {
                return true;
                }
            }    
        }
        return false;
    }

    public void agregarNuevaCita() {
        if (dpFechaCita.getValue() == null || spnHora.getValue() == null
                || txtMotivo.getText().isEmpty() || !rbActiva.isSelected() && !rbCancelada.isSelected()
                && !rbFinalizada.isSelected() || cbxMascota.getValue() == null
                || cbxVeterinario.getValue() == null ){
            // Crear una alerta de advertencia si falta algún campo
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar la Cita");
            alert.showAndWait();
        } else if (existeCitaGuardar(dpFechaCita.getValue(), spnHora.getValue())){
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Mismo Horario");
            alerta.setHeaderText("Esta fecha y hora ya esta reservada");
            alerta.setContentText("Por favor elija otro horario o fecha");
            alerta.showAndWait();
            return;
        } else {
            cita = cargarModeloCita();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{call sp_agregarCita(?,?,?,?,?,?)}");
                enunciado.setDate(1, Date.valueOf(cita.getFechaCita()));
                enunciado.setTime(2, Time.valueOf(cita.getHoraCita())); 
                enunciado.setString(3, cita.getMotivoCita());
                enunciado.setString(4, cita.getEstadoCita());
                enunciado.setInt(5, cita.getIdMascota());
                enunciado.setInt(6, cita.getIdVeterinario());
                cambiarOriginalCita();
                actualizarEstadoFormulario(false);
                int registrosAgregados = enunciado.executeUpdate();
                if (registrosAgregados > 0) {
                    System.out.println("Cita Agregada correctamente");
                    cargarTablaCita();
                    // tablaMascota.getSelectionModel().selectFirst();
                }
            } catch (SQLException e) {
                System.out.println("Error al agregar Cita: " + e.getMessage());
            }
        }
    }   

    public void editarCita() {
        if (dpFechaCita.getValue() == null || spnHora.getValue() == null
                || txtMotivo.getText().isEmpty() || !rbActiva.isSelected() && !rbCancelada.isSelected()
                && !rbFinalizada.isSelected() || cbxMascota.getValue() == null
                || cbxVeterinario.getValue() == null ){
            // Crear una alerta de advertencia si falta algún campo
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar la Cita");
            alert.showAndWait();
        } else if (existeCitaEditar(dpFechaCita.getValue(), spnHora.getValue(),
                Integer.parseInt(txtIdCita.getText()))){
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Mismo Horario");
            alerta.setHeaderText("Esta fecha y hora ya esta reservada");
            alerta.setContentText("Por favor elija otro horario o fecha");
            alerta.showAndWait();
            return;
        } else {     
            cita = cargarModeloCita();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                        .prepareCall("{call sp_actualizarCita(?,?,?,?,?,?,?)}");
                enunciado.setInt(1, cita.getIdCita());
                enunciado.setDate(2, Date.valueOf(cita.getFechaCita()));
                enunciado.setTime(3, Time.valueOf(cita.getHoraCita())); 
                enunciado.setString(4, cita.getMotivoCita());
                enunciado.setString(5, cita.getEstadoCita());
                enunciado.setInt(6, cita.getIdMascota());
                enunciado.setInt(7, cita.getIdVeterinario());
                enunciado.execute();
                cargarTablaCita();  
                cambiarOriginalCita();
                actualizarEstadoFormulario(false);
                tablaCita.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al editar Cita: ");
                e.printStackTrace();
            }
        }    
    }

    public void eliminarCita() {
         Alert alert = new Alert(AlertType.CONFIRMATION);
                alert.setTitle("Eliminacion de Cita");
            alert.setHeaderText("Deceas eliminar esta Cita");
            Optional<ButtonType> resultado = alert.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK){
        cita = tablaCita.getSelectionModel().getSelectedItem();
            try {
                CallableStatement enucniado = Conexion.getInstancia().getConexion()
                        .prepareCall("{Call sp_eliminarCita(?)}");
                enucniado.setInt(1, cita.getIdCita());
                enucniado.execute();
                cargarTablaCita();
                tablaCita.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al eliminar Mascota");
                e.printStackTrace();
            }
        }
    }

    public void limpiarFormulario() {
        txtIdCita.clear();
        dpFechaCita.setValue(null);
        txtMotivo.clear();
        rbActiva.setSelected(false);
        rbCancelada.setSelected(false);
        rbFinalizada.setSelected(true);
        cbxMascota.getSelectionModel().clearSelection();
        cbxVeterinario.getSelectionModel().clearSelection();
    }
    
    public void btnRegresarActionEvent(ActionEvent evento){
        System.out.println("regreso a menu Principal");
        principal.getMenuPrincipalView();
    }
    
    @FXML private void agregarGuardar(){
         if (null != estadoActual)
        switch (estadoActual) {
            case NINGUNO:
                cambiarGuardarCancelar(); 
                estadoActual = EstadoFormulario.AGREGAR;
                limpiarFormulario();
                actualizarEstadoFormulario(true);      
                break;
                
            case AGREGAR:
                System.out.println("Guardar nueva cita");
                agregarNuevaCita();
                break; 
                
            case EDITAR:
                System.out.println("Editar nueva cita");
                editarCita();
                break;
        }
    }
    
    
    @FXML private void cambiarEdicionCita(){
        cambiarGuardarCancelar();
        estadoActual = EstadoFormulario.EDITAR;
        actualizarEstadoFormulario(true);
    }
    @FXML private void cambiarCancelarEliminarCitas() {
        if (estadoActual == EstadoFormulario.NINGUNO) {
            eliminarCita(); 
        } else if (estadoActual == EstadoFormulario.AGREGAR || estadoActual == EstadoFormulario.EDITAR){
            cambiarOriginalCita();
            actualizarEstadoFormulario(false);
        }
    }
    
    private void cambiarGuardarCancelar() {
    btnNuevo.setText("Guardar");
    btnEliminar.setText("Cancelar");
    btnEditar.setDisable(true);
    }

    private void cambiarOriginalCita() {
        btnNuevo.setText("Nuevo");
        btnEliminar.setText("Eliminar");
        btnEditar.setDisable(false);
        estadoActual = EstadoFormulario.NINGUNO;
    }
    
    private void actualizarEstadoFormulario(boolean activo){
        txtIdCita.setDisable(true);
        dpFechaCita.setDisable(!activo);
        spnHora.setDisable(!activo);
        txtMotivo.setDisable(!activo);
        cbxMascota.setDisable(!activo);
        cbxVeterinario.setDisable(!activo);
        rbActiva.setDisable(!activo);
        rbCancelada.setDisable(!activo);
        rbFinalizada.setDisable(!activo);
        tablaCita.setDisable(activo);
        btnBuscar.setDisable(activo);
        dpBuscar.setDisable(activo);
    }
    
    @FXML private void btnSiguienteAccion(){
        int total  = tablaCita.getItems().size();
        int indice = tablaCita.getSelectionModel().getSelectedIndex();
        if (total > 0 ) {
            int siguiente = (indice + 1) % total;
            tablaCita.getSelectionModel().select(siguiente);
            cargarCitaFormulario();
        }
    }
    
    @FXML private void btnAnteriorAccion(){
        int total = tablaCita.getItems().size();
        int indice = tablaCita.getSelectionModel().getSelectedIndex();
        if (total > 0) {
            int anterior = (indice - 1 + total) % total;
            tablaCita.getSelectionModel().select(anterior);
            cargarCitaFormulario();
        }
    }
    
    @FXML private void buscarPorFecha(ActionEvent evento){
        LocalDate fecha  = dpBuscar.getValue();
        ArrayList<Cita> resultadoBusqueda = new ArrayList<>();
        for (Cita cita : listaCitas ){
            if (cita.getFechaCita().equals(fecha)) {
                resultadoBusqueda.add(cita);
            }
        }
        tablaCita.setItems(FXCollections.observableArrayList(resultadoBusqueda));
        if (!resultadoBusqueda.isEmpty()) {
            tablaCita.getSelectionModel().selectFirst();
        }
    }
    
   @FXML private void refrescarLIsta(ActionEvent evento) {
        dpBuscar.setValue(null);
        tablaCita.setItems(listaCitas);

   }
   
    @FXML private void irAMascotas(ActionEvent evento) {
        principal.getMascotaView();
   }
    
    @FXML private void irAVeterinario(ActionEvent evento) {
        principal.getVeterinarioView();
   }

}
