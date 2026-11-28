package rd.itla.almacen;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/*
 * Tarea 4 - Login y mantenimiento de usuarios.
 * Configurar las variables de entorno DB_URL, DB_USER y DB_PASSWORD antes de ejecutar.
 */
public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

class ConexionBD {
    private static final String URL = System.getenv().getOrDefault(
        "DB_URL", "jdbc:mysql://localhost:3306/almacenitlafinal?serverTimezone=UTC");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASS = System.getenv().getOrDefault("DB_PASSWORD", "");

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}

class Usuario {
    private int id;
    private String usuario, nombre, apellido, telefono, correo, password;

    public Usuario(int id, String usuario, String nombre, String apellido,
                   String telefono, String correo, String password) {
        this.id=id; this.usuario=usuario; this.nombre=nombre; this.apellido=apellido;
        this.telefono=telefono; this.correo=correo; this.password=password;
    }
    public int getId(){return id;}
    public String getUsuario(){return usuario;}
    public String getNombre(){return nombre;}
    public String getApellido(){return apellido;}
    public String getTelefono(){return telefono;}
    public String getCorreo(){return correo;}
    public String getPassword(){return password;}
}

class UsuarioDAO {
    public Usuario login(String username, String password) throws SQLException {
        String sql="SELECT idUser, UserName, Nombre, Apellido, Telefono, Email, Password " +
                   "FROM usuarios WHERE UserName=? AND Password=?";
        try(Connection c=ConexionBD.conectar(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1, username); ps.setString(2, password);
            try(ResultSet rs=ps.executeQuery()){
                if(rs.next()) return leer(rs);
            }
        }
        return null;
    }

    public List<Usuario> listar() throws SQLException {
        List<Usuario> lista=new ArrayList<>();
        String sql="SELECT idUser, UserName, Nombre, Apellido, Telefono, Email, Password FROM usuarios ORDER BY idUser";
        try(Connection c=ConexionBD.conectar(); PreparedStatement ps=c.prepareStatement(sql);
            ResultSet rs=ps.executeQuery()){
            while(rs.next()) lista.add(leer(rs));
        }
        return lista;
    }

    public void insertar(Usuario u) throws SQLException {
        String sql="INSERT INTO usuarios (UserName, Nombre, Apellido, Telefono, Email, Password) VALUES (?,?,?,?,?,?)";
        try(Connection c=ConexionBD.conectar(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,u.getUsuario()); ps.setString(2,u.getNombre());
            ps.setString(3,u.getApellido()); ps.setString(4,u.getTelefono());
            ps.setString(5,u.getCorreo()); ps.setString(6,u.getPassword()); ps.executeUpdate();
        }
    }

    public void actualizar(Usuario u) throws SQLException {
        String sql="UPDATE usuarios SET UserName=?, Nombre=?, Apellido=?, Telefono=?, Email=? WHERE idUser=?";
        try(Connection c=ConexionBD.conectar(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,u.getUsuario()); ps.setString(2,u.getNombre());
            ps.setString(3,u.getApellido()); ps.setString(4,u.getTelefono());
            ps.setString(5,u.getCorreo()); ps.setInt(6,u.getId()); ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        try(Connection c=ConexionBD.conectar();
            PreparedStatement ps=c.prepareStatement("DELETE FROM usuarios WHERE idUser=?")){
            ps.setInt(1,id); ps.executeUpdate();
        }
    }

    private Usuario leer(ResultSet rs) throws SQLException {
        return new Usuario(rs.getInt("idUser"), rs.getString("UserName"),
            rs.getString("Nombre"), rs.getString("Apellido"), rs.getString("Telefono"),
            rs.getString("Email"), rs.getString("Password"));
    }
}

class LoginFrame extends JFrame {
    private final JTextField usuario=new JTextField(18);
    private final JPasswordField password=new JPasswordField(18);
    private final UsuarioDAO dao=new UsuarioDAO();

    LoginFrame(){
        setTitle("Almacén ITLA - Login"); setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420,250); setLocationRelativeTo(null);
        JPanel p=new JPanel(new GridBagLayout()); p.setBorder(BorderFactory.createEmptyBorder(20,25,20,25));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(7,7,7,7); g.fill=GridBagConstraints.HORIZONTAL;
        JLabel titulo=new JLabel("INICIAR SESIÓN",SwingConstants.CENTER); titulo.setFont(new Font("Arial",Font.BOLD,20));
        g.gridx=0;g.gridy=0;g.gridwidth=2;p.add(titulo,g); g.gridwidth=1;
        g.gridy=1;g.gridx=0;p.add(new JLabel("Nombre de usuario:"),g);g.gridx=1;p.add(usuario,g);
        g.gridy=2;g.gridx=0;p.add(new JLabel("Contraseña:"),g);g.gridx=1;p.add(password,g);
        JButton entrar=new JButton("Entrar"), registrar=new JButton("Registrarse");
        g.gridy=3;g.gridx=0;p.add(entrar,g);g.gridx=1;p.add(registrar,g);
        entrar.addActionListener(e->iniciar()); registrar.addActionListener(e->{
            new RegistroDialog(this).setVisible(true);
        });
        setContentPane(p);
    }

    private void iniciar(){
        String u=usuario.getText().trim(), pass=new String(password.getPassword());
        if(u.isEmpty()||pass.isEmpty()){
            JOptionPane.showMessageDialog(this,"Debe ingresar su usuario y contraseña, si no está registrado debe registrarse.");
            return;
        }
        try{
            Usuario encontrado=dao.login(u,pass);
            if(encontrado==null){JOptionPane.showMessageDialog(this,"Usuario o contraseña incorrectos.");return;}
            new PrincipalFrame().setVisible(true); dispose();
        }catch(SQLException ex){errorBD(ex);}
    }
    static void errorBD(Exception ex){
        JOptionPane.showMessageDialog(null,"No se pudo conectar con la base de datos.\n"+
            ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
    }
}

class RegistroDialog extends JDialog {
    private final JTextField usuario=new JTextField(20), nombre=new JTextField(20),
        apellido=new JTextField(20), telefono=new JTextField(20), correo=new JTextField(20);
    private final JPasswordField pass=new JPasswordField(20), confirmar=new JPasswordField(20);
    private final UsuarioDAO dao=new UsuarioDAO();

    RegistroDialog(JFrame padre){
        super(padre,"Registro de usuario",true); setSize(450,430);setLocationRelativeTo(padre);
        JPanel form=new JPanel(new GridLayout(0,2,8,8));form.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        agregar(form,"Nombre de usuario:",usuario);agregar(form,"Nombre:",nombre);
        agregar(form,"Apellido:",apellido);agregar(form,"Teléfono:",telefono);
        agregar(form,"Correo electrónico:",correo);agregar(form,"Contraseña:",pass);
        agregar(form,"Confirmar contraseña:",confirmar);
        JButton guardar=new JButton("Registrar"), cancelar=new JButton("Cancelar");
        form.add(guardar);form.add(cancelar);guardar.addActionListener(e->registrar());cancelar.addActionListener(e->dispose());
        setContentPane(form);
    }
    private void agregar(JPanel p,String etiqueta,JComponent campo){p.add(new JLabel(etiqueta));p.add(campo);}
    private void registrar(){
        String[] nombres={"Nombre de usuario","Nombre","Apellido","Teléfono","Correo electrónico","Contraseña","Confirmar contraseña"};
        String[] valores={usuario.getText().trim(),nombre.getText().trim(),apellido.getText().trim(),
            telefono.getText().trim(),correo.getText().trim(),new String(pass.getPassword()),new String(confirmar.getPassword())};
        for(int i=0;i<valores.length;i++) if(valores[i].isEmpty()){
            JOptionPane.showMessageDialog(this,"Falta completar el campo: "+nombres[i]);return;
        }
        if(!valores[5].equals(valores[6])){
            JOptionPane.showMessageDialog(this,"La contraseña y su confirmación no coinciden.");return;
        }
        try{
            dao.insertar(new Usuario(0,valores[0],valores[1],valores[2],valores[3],valores[4],valores[5]));
            JOptionPane.showMessageDialog(this,"Usuario registrado correctamente.");dispose();
        }catch(SQLException ex){LoginFrame.errorBD(ex);}
    }
}

class PrincipalFrame extends JFrame {
    private final UsuarioDAO dao=new UsuarioDAO();
    private final DefaultTableModel modelo=new DefaultTableModel(
        new String[]{"ID","Nombre","Apellido","Teléfono","Correo electrónico","Usuario"},0){
        public boolean isCellEditable(int row,int col){return false;}
    };
    private final JTable tabla=new JTable(modelo);

    PrincipalFrame(){
        setTitle("Almacén ITLA - Usuarios registrados");setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(850,450);setLocationRelativeTo(null);
        JPanel p=new JPanel(new BorderLayout(10,10));p.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        p.add(new JLabel("Usuarios registrados"),BorderLayout.NORTH);p.add(new JScrollPane(tabla),BorderLayout.CENTER);
        JPanel botones=new JPanel(new FlowLayout());
        JButton nuevo=new JButton("Nuevo"), actualizar=new JButton("Actualizar"),
            eliminar=new JButton("Eliminar"), cerrar=new JButton("Cerrar sesión");
        botones.add(nuevo);botones.add(actualizar);botones.add(eliminar);botones.add(cerrar);p.add(botones,BorderLayout.SOUTH);
        // Abrir el formulario y actualizar la tabla al cerrarlo.
nuevo.addActionListener(e -> {
    RegistroDialog dialogo = new RegistroDialog(this);
    dialogo.setVisible(true);

    // Actualizar automáticamente los usuarios.
    cargar();
});
        actualizar.addActionListener(e->actualizarSeleccionado());
        eliminar.addActionListener(e->eliminarSeleccionado());
        cerrar.addActionListener(e->{new LoginFrame().setVisible(true);dispose();});
        setContentPane(p);cargar();
    }
    private void cargar(){
        modelo.setRowCount(0);
        try{for(Usuario u:dao.listar()) modelo.addRow(new Object[]{u.getId(),u.getNombre(),u.getApellido(),u.getTelefono(),u.getCorreo(),u.getUsuario()});}
        catch(SQLException ex){LoginFrame.errorBD(ex);}
    }
    private Usuario seleccionado(){
        int fila=tabla.getSelectedRow();
        if(fila<0){JOptionPane.showMessageDialog(this,"Seleccione un usuario de la tabla.");return null;}
        int id=(int)modelo.getValueAt(fila,0);
        try{for(Usuario u:dao.listar())if(u.getId()==id)return u;}
        catch(SQLException ex){LoginFrame.errorBD(ex);}return null;
    }
    private void actualizarSeleccionado(){
        Usuario u=seleccionado();if(u==null)return;
        JTextField[] campos={new JTextField(u.getUsuario()),new JTextField(u.getNombre()),new JTextField(u.getApellido()),new JTextField(u.getTelefono()),new JTextField(u.getCorreo())};
        String[] etiquetas={"Usuario","Nombre","Apellido","Teléfono","Correo"};
        JPanel panel=new JPanel(new GridLayout(0,2,5,5));
        for(int i=0;i<campos.length;i++){panel.add(new JLabel(etiquetas[i]));panel.add(campos[i]);}
        if(JOptionPane.showConfirmDialog(this,panel,"Actualizar usuario",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            for(JTextField c:campos)if(c.getText().trim().isEmpty()){JOptionPane.showMessageDialog(this,"Todos los campos son obligatorios.");return;}
            try{dao.actualizar(new Usuario(u.getId(),campos[0].getText().trim(),campos[1].getText().trim(),campos[2].getText().trim(),campos[3].getText().trim(),campos[4].getText().trim(),u.getPassword()));cargar();}
            catch(SQLException ex){LoginFrame.errorBD(ex);}
        }
    }
    private void eliminarSeleccionado(){
        Usuario u=seleccionado();if(u==null)return;
        if(JOptionPane.showConfirmDialog(this,"¿Desea eliminar a "+u.getNombre()+" "+u.getApellido()+"?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            try{dao.eliminar(u.getId());cargar();}catch(SQLException ex){LoginFrame.errorBD(ex);}
        }
    }
}