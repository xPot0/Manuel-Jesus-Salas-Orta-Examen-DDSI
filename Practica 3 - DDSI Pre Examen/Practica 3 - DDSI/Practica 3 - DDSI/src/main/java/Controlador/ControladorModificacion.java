/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Actividad;
import Modelo.ActividadDAO;
import Modelo.Monitor;
import Modelo.MonitorDAO;
import Modelo.Socio;
import Modelo.SocioDAO;
import Vista.VistaInscripciones;
import Vista.VistaMensajes;
import Vista.VistaModSoc;
import Vista.VistaModificacionMonitor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.swing.DefaultListModel;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

/**
 *
 * @author Manuel Jesus Salas
 */
public class ControladorModificacion implements ActionListener {
    private final SessionFactory sessionFactory;
    private final VistaModificacionMonitor vModMon;
    private final VistaModSoc vModSoc;
    private VistaMensajes vistaMensajes;
    private final MonitorDAO monitorDAO;
    private final SocioDAO socioDAO;
    private final ActividadDAO actividadDAO;
    private Session sesion;
    
    ControladorModificacion(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.vModMon = new VistaModificacionMonitor();
        vModSoc = new VistaModSoc();
        vistaMensajes = new VistaMensajes();
        monitorDAO = new MonitorDAO();
        actividadDAO = new ActividadDAO();
        socioDAO = new SocioDAO();
        addListeners();
        
        GestionTablasActividad.inicializarTablaActividadesSoc(vModSoc);
        GestionTablasActividad.dibujarTablaActividadesSoc(vModSoc);
    }
    
    private void addListeners() {
        vModMon.Buscar.addActionListener(this);
        vModSoc.BuscarSoc.addActionListener(this);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "Buscar":
                limpiarMon();
                String dni = vModMon.ModificacionDni.getText();
                if(vModMon.ModificacionDni.getText().isEmpty()){
                    vistaMensajes.Mensaje(vModMon, "error", "No se ha indicado ningun dni");
                }else{
                    buscarMonitordni(dni);
                }
            break;
            case "BuscarSoc":
                limpiarSoc();
                String cod = vModSoc.codsoc.getText();
                if(vModSoc.codsoc.getText().isEmpty()){
                    vistaMensajes.Mensaje(vModMon, "error", "No se ha indicado ningun codigo de socio");
                }else{
                    buscarSoc(cod);
                }
                break;
        }
    }
    // IMPORTANTE: CUANDO LE DAS A BUSCAR SE TOMA SU RATO PARA MOSTRAR LOS DATOS POR PANTALLA GRACIAS POR TU ATENCION =D
    public void buscarSoc(String codigo){ 
        sesion = this.sessionFactory.openSession();
        try {
            Socio s = socioDAO.socioID(sesion, codigo);
            
           if(s==null){
              throw new Exception("Error el socio no existe");
               
           }else{
           
           vModSoc.nombre.setText(s.getNombre());
           vModSoc.Categoria.setText(""+s.getCategoria());
           
           //Socio socioCompleto = new SocioDAO().numSocio(sesion, s.getNumeroSocio());
           
           Set<Actividad> misActividades = s.getActividades();

            ArrayList<Actividad> ac = new ArrayList<>();
            
            int costemen=0;
            int cuota=0;
            for (Actividad actividades : misActividades){
                costemen+=actividades.getPrecioBaseMes();
                ac.add(actividades);
            }
            
           Character cat = s.getCategoria();
           switch(cat){
               case 'A':
                   cuota = costemen;
                   break;
               case 'B':
                   cuota = (int) (costemen *(0.9F));
                   break;
               case 'C':
                   cuota = (int) (costemen *(0.8F));
                   break;
               case 'D':
                   cuota = (int) (costemen *(0.7F));
                   break;
               case 'E':
                   cuota = (int) (costemen *(0.6F));
                   break;
           }
           
           vModSoc.Costemen.setText(""+costemen);
           vModSoc.CuotaMen.setText(""+cuota);
           actualizarTablaActividades(ac);
           
           }
        } catch (Exception e) {
            vistaMensajes.Mensaje(vModMon, "error", "error en la busqueda del socio");
        }finally{
            if (sesion != null && sesion.isOpen()) {
                    sesion.close();
                }
        }
        
        
   
    
    }
    
    void actualizarTablaActividades(List<Actividad> a) {
        Session s = sessionFactory.openSession();
        try {
            List<Actividad> actividades = a;
            GestionTablasActividad.vaciarTablaActividades();
            GestionTablasActividad.rellenarTablaActividadesSoc(new ArrayList<>(actividades));
        } catch (Exception ex) {
            vistaMensajes.Mensaje(null, "error", "Error en la petición de actividades");
        } finally {
            if (s != null && s.isOpen()) {
                s.close();
            }
        }
    }

    
    public void lanzaMon(){
        limpiarMon();
        vModMon.setLocationRelativeTo(null);
        vModMon.setVisible(true);
    }
    
    public void lanzaSoc(){
        limpiarSoc();
        vModSoc.setLocationRelativeTo(null);
        vModSoc.setVisible(true);
    }
    
    public void limpiarMon(){
        vModMon.NombreMon.setText("");
        vModMon.NumeroAct.setText("");
        vModMon.NumeroSocios.setText("");
    }
    
    public void limpiarSoc(){
        vModSoc.Categoria.setText("");
        vModSoc.Costemen.setText("");
        vModSoc.CuotaMen.setText("");
        vModSoc.nombre.setText("");
        GestionTablasActividad.vaciarTablaActividades();
    }
    
    // IMPORTANTE: DESPUES DE HACER EL EJERCICIO 2 ESTE METODO TB TARDA UN RATO EN MOSTRAR LAS COSAS, NS PQ, IGUAL ES PQ ESTA VIENDO AL BETIS
    public void buscarMonitordni(String dni){
        sesion = this.sessionFactory.openSession();
        try {
            Monitor m = monitorDAO.nombreMonitro(sesion, dni);
           if(m==null){
               throw new Exception("");
           }
           
           vModMon.NombreMon.setText(m.getNombre());
           
          List<Actividad> act = actividadDAO.actividadesMonitorResponsable(sesion, m);
           int nAct = 0;
           int nsoc = 0;
           for (Actividad actividades : act) {
               nAct++;
               List<Socio> s = actividadDAO.sociosInscritosEnActividad(sesion, actividades.getIdActividad());
               
               for (Socio soc : s){
                   nsoc++;
               }
           }
           vModMon.NumeroAct.setText(""+nsoc);
           vModMon.NumeroSocios.setText(""+nsoc);
           
        } catch (Exception e) {
            vistaMensajes.Mensaje(vModMon, "error", "El monitor con dni " + dni + " no existe en la BD" );
        }finally{
            if (sesion != null && sesion.isOpen()) {
                    sesion.close();
                }
        }
    }
    
}
