package bd;

import java.sql.Statement; //cuidado que no sea Beans que sea sql
import java.time.LocalDate;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import domain.Actor;
import domain.Director;
import domain.Pelicula;
import domain.Pelicula.Genero;

public class GestorBD {
	
	private Connection conn;
	
	public void conectar() throws SQLException { // hacemos esto en vez de un try/catch 
			conn = DriverManager.getConnection("jdbc:sqlite:resources/db/peliculas.sqlite");

	}
		
	public void desconectar() throws SQLException { //devuelve la excepcion para que no se asuste con los posibles errores
		conn.close();
	}
		
	public List<Pelicula> obtenerPelis() throws SQLException {
		List<Pelicula> result = new ArrayList<>();

		String sql = "SELECT p.codigoPeli, p.sinopsis, p.nombrePeli, p.duracion, "
				+ "p.genero, p.generoSecundario, p.rating, p.fecha, "
				+ "d.codigoDir, d.nombre AS nombreDirector, d.apellidos AS apellidosDirector, d.pais, "
				+ "a.codigoAct, a.nombre AS nombreActor, a.apellidos AS apellidosActor "
				+ "FROM Pelicula p "
				+ "JOIN Director d ON p.codigoDir = d.codigoDir "
				+ "JOIN Actor a ON p.codigoAct = a.codigoAct";

		try (Statement stmt = conn.createStatement();
			 ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				int codigoPeli = rs.getInt("codigoPeli");
				String sinopsis = rs.getString("sinopsis");
				String nombrePeli = rs.getString("nombrePeli");
				double duracion = rs.getDouble("duracion");

				Genero genero = Genero.valueOf(rs.getString("genero"));
				String genSecStr = rs.getString("generoSecundario");
				Genero generoSecundario = (genSecStr != null) ? Genero.valueOf(genSecStr) : null;

				int rating = rs.getInt("rating");
				LocalDate fecha = LocalDate.parse(rs.getString("fecha"));

				Director director = new Director(
						rs.getString("codigoDir"),
						rs.getString("nombreDirector"),
						rs.getString("apellidosDirector"),
						rs.getString("pais")
				);

				Actor actor = new Actor(
						rs.getString("codigoAct"),
						rs.getString("nombreActor"),
						rs.getString("apellidosActor")
				);

				Pelicula p = new Pelicula(
						codigoPeli, sinopsis, nombrePeli, duracion,
						genero, generoSecundario, rating, fecha, director, actor
				);
				result.add(p);
			}
		}

		return result;
	}
	public int insertarPelicula(Pelicula p) throws SQLException {
		String sql = "INSERT INTO Pelicula (codigoPeli, nombrePeli, sinopsis, duracion, "
				+ "genero, generoSecundario, dia, mes, anyo, fecha, rating, codigoDir, codigoAct) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, p.getCodigoPeli());
			stmt.setString(2, p.getNombrePeli());
			stmt.setString(3, p.getSinopsis());
			stmt.setDouble(4, p.getDuracion());
			stmt.setString(5, p.getGenero().name());
			
			if (p.getGeneroSecundario() != null) {
				stmt.setString(6, p.getGeneroSecundario().name());
			} else {
				stmt.setNull(6, java.sql.Types.VARCHAR);
			}
			
			stmt.setInt(7, p.getDia());
			stmt.setInt(8, p.getMes());
			stmt.setInt(9, p.getAnyo());
			stmt.setString(10, p.getFecha().toString());
			stmt.setInt(11, p.getRating());
			stmt.setString(12, p.getDirector().getCodigoDir());
			stmt.setString(13, p.getActor().getCodigoAct());

			return stmt.executeUpdate();
		}
	}

	public int borrarPelicula(int codigoPeli) throws SQLException {
		String sql = "DELETE FROM Pelicula WHERE codigoPeli = ?";
		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, codigoPeli);
			return stmt.executeUpdate();
		}
	}

	public boolean existePelicula(String nombrePeli) throws SQLException {
		String sql = "SELECT codigoPeli FROM Pelicula WHERE nombrePeli = ?";
		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, nombrePeli);
			try (ResultSet rs = stmt.executeQuery()) {
				return rs.next();
			}
		}
	}
}