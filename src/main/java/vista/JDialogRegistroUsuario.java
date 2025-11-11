package vista;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*; // Importa todo Swing
import libreria.ArchivoUtil;
import libreria.Constantes;

public class JDialogRegistroUsuario extends JDialog {
    
    private String codigoUsuarioAEditar;
    
    public JDialogRegistroUsuario(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        // --- 1. LLAMA AL DISEÑADOR ---
        initComponents(); // ESTA LÍNEA ES CLAVE

        // --- 2. Lógica Inicial para NUEVO ---
        this.codigoUsuarioAEditar = null; // Asegura que está en modo creación
        setTitle("Registrar Nuevo Usuario");
        // Asegúrate que el JTextField del código en el diseñador se llame 'txtCod'
        txtCod.setText(generarNuevoCodigoUsuario());
        txtCod.setEditable(false); // El código no se edita
        // Configura el ComboBox (Asegúrate que se llame 'cmbRol')
        String[] roles = {"ADMIN", "EMPLEADO"};
        cmbRol.setModel(new DefaultComboBoxModel<>(roles));
        setLocationRelativeTo(null);
    }

    public JDialogRegistroUsuario(JFrame parent, boolean modal, String codigoAEditar) {
        super(parent, modal);
        // --- 1. LLAMA AL DISEÑADOR ---
        initComponents(); // ESTA LÍNEA ES CLAVE

        // --- 2. Lógica Inicial para EDITAR ---
        this.codigoUsuarioAEditar = codigoAEditar;
        setTitle("Editar Usuario");
        // Asegúrate que el JTextField del código en el diseñador se llame 'txtCod'
        txtCod.setEditable(false); // El código no se edita
        // Configura el ComboBox (Asegúrate que se llame 'cmbRol')
        String[] roles = {"ADMIN", "EMPLEADO"};
        cmbRol.setModel(new DefaultComboBoxModel<>(roles));

        cargarDatosUsuario(); // Carga los datos existentes
    }
    
    private void cargarDatosUsuario() {
        // Asegúrate que los nombres (txtCod, txtNombres, etc.) coincidan con el diseñador
        List<String[]> usuarios = ArchivoUtil.leerArchivo(Constantes.RUTA_PERSONAL);
        for (String[] campos : usuarios) {
            // 0:Cod | 1:Apellidos | 2:Nombres | 3:Usuario | 4:Password | 5:Rol
            if (campos.length >= 6 && campos[0].equals(this.codigoUsuarioAEditar)) {
                txtCod.setText(campos[0]);
                txtNombres.setText(campos[2]);
                txtApellidos.setText(campos[1]);
                txtUsuario.setText(campos[3]);
                cmbRol.setSelectedItem(campos[5]);
                txtPassword.setToolTipText("Dejar vacío para no cambiar contraseña");
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Error: No se pudieron cargar los datos del usuario.", "Error", JOptionPane.ERROR_MESSAGE);
        dispose();
    }

    /**
     * Genera el siguiente código de usuario (Ej: E001, E002).
     * (Este método se mantiene igual)
     */
    private String generarNuevoCodigoUsuario() {
        List<String[]> usuarios = ArchivoUtil.leerArchivo(Constantes.RUTA_PERSONAL);
        
        // 1. Definimos un prefijo por defecto si el archivo está vacío
        String prefijoPorDefecto = "E"; // Puedes cambiarlo a "MP" si lo prefieres
        
        if (usuarios.isEmpty()) { 
            return prefijoPorDefecto + "001"; 
        }
        
        try {
            // 2. Obtenemos el último código
            String ultimoCodigo = usuarios.get(usuarios.size() - 1)[0]; // Ej: "MP001"
            
            // 3. --- INICIO DE LA CORRECCIÓN ---
            // Se separamos las letras de los números
            String prefijo = "";
            String parteNumerica = "";

            for (char c : ultimoCodigo.toCharArray()) {
                if (Character.isDigit(c)) {
                    // Es un número, lo añadimos a la parte numérica
                    parteNumerica += c;
                } else {
                    // Es una letra, la añadimos al prefijo
                    prefijo += c;
                }
            }
            // Al final, prefijo = "MP" y parteNumerica = "001"
            
            // 4. Convertimos la parte numérica y sumamos 1
            int nuevoNumero = 1; // Por defecto
            if (!parteNumerica.isEmpty()) {
                 nuevoNumero = Integer.parseInt(parteNumerica) + 1; // 1 + 1 = 2
            }
            
            // Si el prefijo estaba vacío (ej. el código era "123"), usamos el por defecto
            if (prefijo.isEmpty()) {
                prefijo = prefijoPorDefecto;
            }
            
            // 5. Devolvemos el nuevo código formateado (ej: "MP" + "002")
            return prefijo + String.format("%03d", nuevoNumero); // Devuelve "MP002"
            
            // --- FIN DE LA CORRECCIÓN ---

        } catch (Exception e) {
            System.err.println("Error al generar código de usuario, usando fallback: " + e.getMessage());
            // Si todo falla, genera un código basado en el tamaño
            return prefijoPorDefecto + String.format("%03d", usuarios.size() + 1);
        }
    
    }

    /**
     * Procesa el guardado (Crear o Editar), SIN HASHING.
     * (Llamado por el evento del botón Guardar)
     */
    private void procesarGuardado() {
        // Asegúrate que los nombres (txtNombres, txtApellidos, etc.) coincidan con el diseñador
        if (txtNombres.getText().trim().isEmpty() || txtApellidos.getText().trim().isEmpty() || txtUsuario.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombres, Apellidos y Usuario son obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String passwordPlano = new String(txtPassword.getPassword());
        if (codigoUsuarioAEditar == null && passwordPlano.isEmpty()) {
            JOptionPane.showMessageDialog(this, "La Contraseña es obligatoria para nuevos usuarios.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String codigo = txtCod.getText();
        String nombres = txtNombres.getText();
        String apellidos = txtApellidos.getText();
        String usuario = txtUsuario.getText();
        String rol = (String) cmbRol.getSelectedItem();
        String passwordAGuardar;

        if (!passwordPlano.isEmpty()) {
            passwordAGuardar = passwordPlano;
        } else { // Solo puede estar vacío si estamos editando
            passwordAGuardar = obtenerPasswordActual(codigoUsuarioAEditar);
            if (passwordAGuardar == null) {
                JOptionPane.showMessageDialog(this, "Error: No se pudo encontrar la contraseña actual del usuario a editar.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Formato: CodEmp|Apellidos|Nombres|Usuario|PasswordPlano|Rol
        String lineaDeDatos = String.join("|",
                codigo, apellidos, nombres, usuario, passwordAGuardar, rol
        );

        if (codigoUsuarioAEditar == null) { // Modo Crear
            ArchivoUtil.escribirLinea(Constantes.RUTA_PERSONAL, lineaDeDatos);
            JOptionPane.showMessageDialog(this, "Usuario registrado exitosamente.");
        } else { // Modo Editar
            actualizarLineaEnArchivo(lineaDeDatos);
            JOptionPane.showMessageDialog(this, "Usuario actualizado exitosamente.");
        }
        dispose(); // Cierra el JDialog
    }

    /**
     * Busca la contraseña EN TEXTO PLANO actual de un usuario en el archivo.
     * (Este método se mantiene igual)
     */
    private String obtenerPasswordActual(String codigoUsuario) {
        List<String[]> usuarios = ArchivoUtil.leerArchivo(Constantes.RUTA_PERSONAL);
        for (String[] campos : usuarios) {
            if (campos.length >= 5 && campos[0].equals(codigoUsuario)) {
                return campos[4];
            }
        }
        return null;
    }

    /**
     * Reemplaza la línea del usuario editado en el archivo.
     * (Este método se mantiene igual)
     */
    private void actualizarLineaEnArchivo(String nuevaLineaDeDatos) {
        String ruta = Constantes.RUTA_PERSONAL;
        List<String[]> lineasOriginales = ArchivoUtil.leerArchivo(ruta);
        List<String> lineasActualizadas = new ArrayList<>();
        for (String[] campos : lineasOriginales) {
            if (campos.length > 0 && campos[0].equals(this.codigoUsuarioAEditar)) {
                lineasActualizadas.add(nuevaLineaDeDatos);
            } else {
                lineasActualizadas.add(String.join("|", campos));
            }
        }
        ArchivoUtil.reescribirArchivoCompleto(ruta, lineasActualizadas);
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnCancelar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        lblRol = new javax.swing.JLabel();
        lblPassword = new javax.swing.JLabel();
        lblUsuario = new javax.swing.JLabel();
        lblApellidos = new javax.swing.JLabel();
        lblNombres = new javax.swing.JLabel();
        lblCod = new javax.swing.JLabel();
        cmbRol = new javax.swing.JComboBox();
        txtUsuario = new javax.swing.JTextField();
        txtApellidos = new javax.swing.JTextField();
        txtNombres = new javax.swing.JTextField();
        txtCod = new javax.swing.JTextField();
        txtPassword = new javax.swing.JPasswordField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnCancelar.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnCancelar.setText("Cancelar");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });
        getContentPane().add(btnCancelar, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 360, -1, -1));

        btnGuardar.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnGuardar.setText("Guardar");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        getContentPane().add(btnGuardar, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 360, -1, -1));

        jPanel1.setBackground(new java.awt.Color(153, 153, 153));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblRol.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblRol.setText("Rol:");
        jPanel1.add(lblRol, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 230, -1, -1));

        lblPassword.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblPassword.setText("Contraseña:");
        jPanel1.add(lblPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 190, -1, -1));

        lblUsuario.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblUsuario.setText("Usuario:");
        jPanel1.add(lblUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 150, -1, -1));

        lblApellidos.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblApellidos.setText("Apellidos:");
        jPanel1.add(lblApellidos, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, -1, -1));

        lblNombres.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblNombres.setText("Nombres:");
        jPanel1.add(lblNombres, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, -1, -1));

        lblCod.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblCod.setText("Código:");
        jPanel1.add(lblCod, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, -1, -1));

        jPanel1.add(cmbRol, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 230, 130, 30));
        jPanel1.add(txtUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 150, 130, -1));
        jPanel1.add(txtApellidos, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 110, 130, -1));
        jPanel1.add(txtNombres, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 70, 130, -1));

        txtCod.setEditable(false);
        jPanel1.add(txtCod, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 30, 130, -1));
        jPanel1.add(txtPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 190, 130, -1));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 60, 290, 270));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        procesarGuardado();
        
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
       
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(JDialogRegistroUsuario.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(JDialogRegistroUsuario.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(JDialogRegistroUsuario.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(JDialogRegistroUsuario.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                JDialogRegistroUsuario dialog = new JDialogRegistroUsuario(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JComboBox cmbRol;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblApellidos;
    private javax.swing.JLabel lblCod;
    private javax.swing.JLabel lblNombres;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblRol;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtCod;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
