package group.digitalspeak.taskly.service;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

public interface ImportExportService {
	void exportWorkspaceData(UUID workspaceId, OutputStream outputStream);

	void importWorkspaceData(UUID workspaceId, InputStream inputStream);
}