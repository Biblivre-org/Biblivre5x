package biblivre.update.v5_1_32;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import biblivre.update.UpdateService;

/**
 * Leva às instalações existentes os campos novos do formulário padrão (541, 773, 650 completo, vocabulário 130, 430,
 * 180, 181, 182 e 185) e suas traduções. Só acrescenta o que falta: não muda linha existente, para não apagar a
 * personalização da biblioteca. Quem quiser o padrão inteiro usa "Restaurar Formulário Catalográfico".
 */
public class Update implements UpdateService {

	@Override
	public String getVersion() {
		return "5.1.32";
	}

	@Override
	public void doUpdate(Connection connection) throws SQLException {
		_run(connection, "/update/v5_1_32/global.sql");
	}

	@Override
	public void doUpdateScopedBySchema(Connection connection) throws SQLException {
		_run(connection, "/update/v5_1_32/schema.sql");
	}

	private void _run(Connection connection, String resource) throws SQLException {
		try (InputStream in = Update.class.getResourceAsStream(resource);
				BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
				Statement statement = connection.createStatement()) {

			String line;

			// um comando por linha
			while ((line = reader.readLine()) != null) {
				if (!line.trim().isEmpty()) {
					statement.execute(line);
				}
			}
		} catch (IOException e) {
			throw new SQLException(e);
		}
	}
}
