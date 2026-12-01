package com.mycompany.proyectodb;

import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.util.UUID;
import javax.swing.*;

/** Punto 33: prueba de integración de la interfaz Swing y MySQL. */
public final class PruebaBotones {
    private static final CotizacionDb DB = new CotizacionDb();
    private static final String NUM = "PRUEBA-" + UUID.randomUUID().toString();
    public static void main(String[] args) throws Exception {
        if (!DB.abrir()) throw new IllegalStateException("MySQL: " + DB.getError());
        DB.cerrar();
        if (DB.buscar(NUM) != null || !DB.getError().isEmpty())
            throw new IllegalStateException("No se pudo comprobar el número de prueba.");
        try {
            SwingUtilities.invokeAndWait(PruebaBotones::probar);
            System.out.println("PRUEBA COMPLETA: todos los casos pasaron.");
        } finally {
            Cotizacion c = (Cotizacion) DB.buscar(NUM);
            if (c != null && DB.borrar(c.getIdCotizacion()) != 1)
                throw new IllegalStateException("No se eliminó el registro temporal " + NUM);
            if (c == null && !DB.getError().isEmpty())
                throw new IllegalStateException("No se pudo comprobar la limpieza: " + DB.getError());
        }
    }
    private static void probar() {
        jdlCotizacion v = new jdlCotizacion();
        try {
            v.setModal(false);
            v.setVisible(true);
            JTextField num = campo(v,"txtNumCotizacion",JTextField.class);
            JTextField desc = campo(v,"txtDescripcion",JTextField.class);
            JTextField precio = campo(v,"txtPrecio",JTextField.class);
            JSpinner porcentaje = campo(v,"spnPorcentaje",JSpinner.class);
            JTable tabla = campo(v,"tbDatos",JTable.class);
            JComboBox<?> filtro = campo(v,"cmbStatus",JComboBox.class);
            comprobar(!desc.isEnabled(),"Inicio: captura bloqueada");
            pulsar(v,"btnNuevo");
            comprobar(desc.isEnabled(),"Nuevo");
            num.setText(NUM); desc.setText("Temporal");
            pulsar(v,"btnLimpiar");
            comprobar(num.getText().isEmpty() && desc.getText().isEmpty(),"Limpiar");
            pulsar(v,"btnCancelar");
            comprobar(!desc.isEnabled(),"Cancelar");
            pulsar(v,"btnNuevo");
            dialogo(v,"btnGuardar",JOptionPane.OK_OPTION,"Completa los campos");
            comprobar(desc.isEnabled(),"Validación de campos vacíos");
            num.setText(NUM); desc.setText("Prueba de integración"); precio.setText("12000"); porcentaje.setValue(20.0);
            dialogo(v,"btnGuardar",JOptionPane.OK_OPTION,"Cotización guardada.");
            Cotizacion c = buscar();
            int id = c.getIdCotizacion();
            comprobar(c.getStatus()==0 && c.getPrecio()==12000f && c.getPorcentaje()==20f,"Guardar alta");
            comprobar(Math.abs(c.calcularPagoInicial()-2400f)<0.01f && Math.abs(c.calcularPagoMensual()-800f)<0.01f,"Cálculos");
            comprobar(fila(tabla,id)>=0 && consulta(0,id),"Alta en tabla y mostrarTabla(0)");
            num.setText(NUM); pulsar(v,"btnBuscar");
            comprobar(desc.isEnabled() && "Prueba de integración".equals(desc.getText()),"Buscar");
            desc.setText("Prueba modificada"); precio.setText("15000");
            dialogo(v,"btnGuardar",JOptionPane.OK_OPTION,"Cotización guardada.");
            c = buscar();
            comprobar(c.getIdCotizacion()==id && c.getPrecio()==15000f && "Prueba modificada".equals(c.getDescripcion()),"Modificar sin duplicar");
            int row = fila(tabla,id);
            comprobar(row>=0 && "Prueba modificada".equals(tabla.getValueAt(row,2)),"Tabla actualizada");
            tabla.setRowSelectionInterval(row,row);
            pulsar(v,"btnDeshabilitar");
            comprobar(buscar().getStatus()==1 && fila(tabla,id)==-1,"Deshabilitar");
            filtro.setSelectedIndex(1);
            row = fila(tabla,id);
            comprobar(row>=0 && consulta(1,id),"Filtro inactivas y mostrarTabla(1)");
            tabla.setRowSelectionInterval(row,row);
            pulsar(v,"btnHabilitar");
            comprobar(buscar().getStatus()==0 && fila(tabla,id)==-1,"Habilitar");
            filtro.setSelectedIndex(0);
            comprobar(fila(tabla,id)>=0,"Filtro activas");
            dialogo(v,"btnCerrar",JOptionPane.NO_OPTION,"¿Deseas cerrar la ventana?");
            comprobar(v.isDisplayable(),"Cerrar: No");
            dialogo(v,"btnCerrar",JOptionPane.YES_OPTION,"¿Deseas cerrar la ventana?");
            comprobar(!v.isDisplayable(),"Cerrar: Sí");
        } finally { v.dispose(); }
    }
    private static Cotizacion buscar() {
        Cotizacion c=(Cotizacion)DB.buscar(NUM);
        comprobar(c!=null,"Registro temporal encontrado"); return c;
    }
    private static boolean consulta(int status,int id) {
        try(ResultSet rs=DB.mostrarTabla(status)) {
            if(rs==null) throw new IllegalStateException(DB.getError());
            boolean encontrado=false;
            while(rs.next()) {
                if(rs.getInt("status")!=status) throw new AssertionError("Filtro incorrecto");
                if(rs.getInt("idCotizacion")==id) encontrado=true;
            }
            return encontrado;
        } catch(Exception e) { throw new AssertionError(e); }
    }
    private static int fila(JTable tabla,int id) {
        for(int i=0;i<tabla.getRowCount();i++) if(((Number)tabla.getValueAt(i,0)).intValue()==id) return i;
        return -1;
    }
    private static <T> T campo(jdlCotizacion v,String nombre,Class<T> tipo) {
        try { Field f=jdlCotizacion.class.getDeclaredField(nombre); f.setAccessible(true); return tipo.cast(f.get(v)); }
        catch(ReflectiveOperationException e) { throw new AssertionError(e); }
    }
    private static void pulsar(jdlCotizacion v,String nombre) {
        JButton b=campo(v,nombre,JButton.class); comprobar(b.isEnabled(),nombre+" disponible"); b.doClick(0);
    }
    private static JOptionPane panel(Component c) {
        if(c instanceof JOptionPane) return (JOptionPane)c;
        if(c instanceof Container) for(Component hijo:((Container)c).getComponents()) { JOptionPane p=panel(hijo); if(p!=null)return p; }
        return null;
    }
    private static void dialogo(jdlCotizacion v,String boton,int opcion,String esperado) {
        String[] visto={null};
        Timer t=new Timer(30,e->{
            for(Window w:Window.getWindows()) {
                if(w==v || !w.isShowing() || !(w instanceof JDialog)) continue;
                JOptionPane p=panel(w);
                if(p!=null){visto[0]=String.valueOf(p.getMessage());p.setValue(opcion);return;}
            }
        });
        t.start(); try { pulsar(v,boton); } finally { t.stop(); }
        comprobar(visto[0]!=null && visto[0].contains(esperado),boton+": diálogo esperado");
    }
    private static void comprobar(boolean ok,String mensaje) {
        if(!ok) throw new AssertionError(mensaje);
        System.out.println("OK: "+mensaje);
    }
}
