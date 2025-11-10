package com.gestionempleados.dao;

import com.gestionempleados.modelo.Funcionario;
import com.gestionempleados.conexion.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FuncionarioDAO {

    // Inserta un nuevo funcionario y devuelve el id generado
    public int crear(Funcionario f) throws DAOException {
        String sql = "INSERT INTO Funcionario (tipo_identificacion, numero_identificacion, nombres, apellidos, estado_civil, sexo, direccion, telefono, fecha_nacimiento) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, f.getTipoIdentificacion());
            ps.setString(2, f.getNumeroIdentificacion());
            ps.setString(3, f.getNombres());
            ps.setString(4, f.getApellidos());
            ps.setString(5, f.getEstadoCivil());
            ps.setString(6, f.getSexo());
            ps.setString(7, f.getDireccion());
            ps.setString(8, f.getTelefono());
            // fecha_nacimiento como DATE, si campo vacio -> null
            if (f.getFechaNacimiento() == null || f.getFechaNacimiento().trim().isEmpty()) {
                ps.setNull(9, Types.DATE);
            } else {
                ps.setDate(9, Date.valueOf(f.getFechaNacimiento()));
            }

            int affected = ps.executeUpdate();
            if (affected == 0) throw new DAOException("No se insertó el funcionario.");

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                } else {
                    throw new DAOException("No se pudo obtener el ID generado.");
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Error al crear funcionario: " + e.getMessage(), e);
        }
    }

    // Actualiza un funcionario existente
    public void actualizar(Funcionario f) throws DAOException {
        String sql = "UPDATE Funcionario SET tipo_identificacion=?, numero_identificacion=?, nombres=?, apellidos=?, estado_civil=?, sexo=?, direccion=?, telefono=?, fecha_nacimiento=? WHERE id=?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, f.getTipoIdentificacion());
            ps.setString(2, f.getNumeroIdentificacion());
            ps.setString(3, f.getNombres());
            ps.setString(4, f.getApellidos());
            ps.setString(5, f.getEstadoCivil());
            ps.setString(6, f.getSexo());
            ps.setString(7, f.getDireccion());
            ps.setString(8, f.getTelefono());
            if (f.getFechaNacimiento() == null || f.getFechaNacimiento().trim().isEmpty()) {
                ps.setNull(9, Types.DATE);
            } else {
                ps.setDate(9, Date.valueOf(f.getFechaNacimiento()));
            }
            ps.setInt(10, f.getId());

            int updated = ps.executeUpdate();
            if (updated == 0) throw new DAOException("No se actualizó. Verifique el ID especificado.");
        } catch (SQLException e) {
            throw new DAOException("Error al actualizar funcionario: " + e.getMessage(), e);
        }
    }

    // Elimina un funcionario por id
    public void eliminar(int id) throws DAOException {
        String sql = "DELETE FROM Funcionario WHERE id = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int deleted = ps.executeUpdate();
            if (deleted == 0) throw new DAOException("No se eliminó. ID no existe.");
        } catch (SQLException e) {
            throw new DAOException("Error al eliminar funcionario: " + e.getMessage(), e);
        }
    }

    // Lista todos los Funcionario
    public List<Funcionario> listarTodos() throws DAOException {
        String sql = "SELECT id, tipo_identificacion, numero_identificacion, nombres, apellidos, estado_civil, sexo, direccion, telefono, fecha_nacimiento FROM Funcionario ORDER BY id";
        List<Funcionario> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Funcionario f = mapRow(rs);
                lista.add(f);
            }
            return lista;
        } catch (SQLException e) {
            throw new DAOException("Error al listar Funcionario: " + e.getMessage(), e);
        }
    }

    // Busca por ID
    public Funcionario buscarPorId(int id) throws DAOException {
        String sql = "SELECT id, tipo_identificacion, numero_identificacion, nombres, apellidos, estado_civil, sexo, direccion, telefono, fecha_nacimiento FROM Funcionario WHERE id = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException e) {
            throw new DAOException("Error al buscar funcionario por ID: " + e.getMessage(), e);
        }
    }

    // Busca por número de identificación
    public Funcionario buscarPorNumeroIdentificacion(String numero) throws DAOException {
        String sql = "SELECT id, tipo_identificacion, numero_identificacion, nombres, apellidos, estado_civil, sexo, direccion, telefono, fecha_nacimiento FROM Funcionario WHERE numero_identificacion = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException e) {
            throw new DAOException("Error al buscar funcionario por número: " + e.getMessage(), e);
        }
    }

    private Funcionario mapRow(ResultSet rs) throws SQLException {
        Funcionario f = new Funcionario();
        f.setId(rs.getInt("id"));
        f.setTipoIdentificacion(rs.getString("tipo_identificacion"));
        f.setNumeroIdentificacion(rs.getString("numero_identificacion"));
        f.setNombres(rs.getString("nombres"));
        f.setApellidos(rs.getString("apellidos"));
        f.setEstadoCivil(rs.getString("estado_civil"));
        f.setSexo(rs.getString("sexo"));
        f.setDireccion(rs.getString("direccion"));
        f.setTelefono(rs.getString("telefono"));
        Date d = rs.getDate("fecha_nacimiento");
        f.setFechaNacimiento(d == null ? "" : d.toLocalDate().toString());
        return f;
    }
}
