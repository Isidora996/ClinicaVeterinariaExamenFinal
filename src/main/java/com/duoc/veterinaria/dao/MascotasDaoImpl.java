package com.duoc.veterinaria.dao;

import com.duoc.veterinaria.database.ConexionDB;
import com.duoc.veterinaria.model.Conejo;
import com.duoc.veterinaria.model.Gato;
import com.duoc.veterinaria.model.Mascota;
import com.duoc.veterinaria.model.Perro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MascotasDaoImpl implements MascotasDao {
    private static final String COLUMNAS =
            "id, esterilizada, descripcion, anioNacimiento, pesoKg, tipo, esDeRaza, tamanio, esDeInterior, tipoPelaje, " +
            "raza, orejasCaidas, horasFueraJaula, largoOrejasCm";

    private static final String LISTAR = "SELECT " + COLUMNAS + " FROM mascotas ORDER BY id";

    private static final String CREAR = "INSERT INTO mascotas " +
            "(esterilizada, descripcion, anioNacimiento, pesoKg, tipo, esDeRaza, tamanio, esDeInterior, tipoPelaje, " +
            "raza, orejasCaidas, horasFueraJaula, largoOrejasCm) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String ACTUALIZAR = "UPDATE mascotas SET " +
            "esterilizada = ?, descripcion = ?, anioNacimiento = ?, pesoKg = ?, tipo = ?, " +
            "esDeRaza = ?, tamanio = ?, esDeInterior = ?, tipoPelaje = ?, " +
            "raza = ?, orejasCaidas = ?, horasFueraJaula = ?, largoOrejasCm = ? " +
            "WHERE id = ?";

    private static final String ELIMINAR = "DELETE FROM mascotas WHERE id = ?";

    private static final String BUSCAR_POR_ID = "SELECT " + COLUMNAS + " FROM mascotas WHERE id = ?";

    @Override
    public List<Mascota> obtenerMascotas() throws MascotasDaoException {
        List<Mascota> listado = new ArrayList<>();
        try (
                Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(LISTAR);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                Mascota m = mapearFila(rs);
                if (m != null) {
                    listado.add(m);
                }
            }
        } catch (SQLException ex) {
            System.out.println("error SQL: " + ex.getMessage());
            throw new MascotasDaoException("error SQL al listar mascotas: " + ex.getMessage());
        }
        return listado;
    }

    @Override
    public Mascota obtenerMascotaPorId(Long id) throws MascotasDaoException {
        Mascota m = null;
        try (
                Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(BUSCAR_POR_ID)
        ) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    m = mapearFila(rs);
                }
            }
        } catch (SQLException ex) {
            System.out.println("error SQL: " + ex.getMessage());
            throw new MascotasDaoException("error SQL al buscar mascota: " + ex.getMessage());
        }
        return m;
    }

    @Override
    public void crearMascota(Mascota mascota) throws MascotasDaoException {
        try (
                Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(CREAR)
        ) {
            cargarParametros(ps, mascota);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("error SQL: " + ex.getMessage());
            throw new MascotasDaoException("error SQL al crear mascota: " + ex.getMessage());
        }
    }

    @Override
    public void actualizarMascota(Long id, Mascota mascota) throws MascotasDaoException {
        try (
                Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(ACTUALIZAR)
        ) {
            cargarParametros(ps, mascota);
            ps.setLong(14, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("error SQL: " + ex.getMessage());
            throw new MascotasDaoException("error SQL al actualizar mascota: " + ex.getMessage());
        }
    }

    @Override
    public void eliminarMascotaPorId(Long id) throws MascotasDaoException {
        try (
                Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(ELIMINAR)
        ) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("error SQL: " + ex.getMessage());
            throw new MascotasDaoException("error SQL al eliminar mascota: " + ex.getMessage());
        }
    }

    private Mascota mapearFila(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        Long id = rs.getLong("id");
        Boolean esterilizada = rs.getBoolean("esterilizada");
        String descripcion = rs.getString("descripcion");
        Integer anioNacimiento = rs.getInt("anioNacimiento");
        Double pesoKg = rs.getDouble("pesoKg");

        if ("perro".equals(tipo)) {
            return new Perro(id, esterilizada, descripcion, anioNacimiento, pesoKg,
                    rs.getBoolean("esDeRaza"), rs.getString("tamanio"));
        } else if ("gato".equals(tipo)) {
            return new Gato(id, esterilizada, descripcion, anioNacimiento, pesoKg,
                    rs.getBoolean("esDeInterior"), rs.getString("tipoPelaje"));
        } else if ("conejo".equals(tipo)) {
            return new Conejo(id, esterilizada, descripcion, anioNacimiento, pesoKg,
                    rs.getString("raza"), rs.getBoolean("orejasCaidas"),
                    rs.getInt("horasFueraJaula"), rs.getDouble("largoOrejasCm"));
        }
        return null;
    }

    private void cargarParametros(PreparedStatement ps, Mascota mascota) throws SQLException {
        ps.setBoolean(1, mascota.getEsterilizada());
        ps.setString(2, mascota.getDescripcion());
        ps.setInt(3, mascota.getAnioNacimiento());
        ps.setDouble(4, mascota.getPesoKg());

        ps.setBoolean(6, false);
        ps.setNull(7, Types.VARCHAR);
        ps.setBoolean(8, false);
        ps.setNull(9, Types.VARCHAR);
        ps.setNull(10, Types.VARCHAR);
        ps.setBoolean(11, false);
        ps.setNull(12, Types.INTEGER);
        ps.setNull(13, Types.DOUBLE);

        if (mascota instanceof Perro) {
            Perro p = (Perro) mascota;
            ps.setString(5, "perro");
            ps.setBoolean(6, p.getEsDeRaza());
            ps.setString(7, p.getTamanio());
        } else if (mascota instanceof Gato) {
            Gato g = (Gato) mascota;
            ps.setString(5, "gato");
            ps.setBoolean(8, g.getEsDeInterior());
            ps.setString(9, g.getTipoPelaje());
        } else if (mascota instanceof Conejo) {
            Conejo c = (Conejo) mascota;
            ps.setString(5, "conejo");
            ps.setString(10, c.getRaza());
            ps.setBoolean(11, c.getOrejasCaidas());
            ps.setInt(12, c.getHorasFueraJaula());
            ps.setDouble(13, c.getLargoOrejasCm());
        } else {
            throw new SQLException("tipo de mascota no soportado: " + mascota.getClass().getSimpleName());
        }
    }

    public static void main(String[] args) {
        MascotasDao dao = new MascotasDaoImpl();

        List<Mascota> listado = dao.obtenerMascotas();
        for (Mascota m : listado) {
            System.out.println(m.toString() + " -> " + m.getEtapaVida());
        }
    }
}
