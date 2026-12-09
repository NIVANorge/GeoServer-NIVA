package niva.geoserver.process;

import java.io.File;
import java.io.IOException;

import org.geoserver.platform.GeoServerExtensions;
import org.geoserver.platform.GeoServerResourceLoader;
import org.geotools.geopkg.GeoPackage;
import org.geotools.process.ProcessException;
import org.geotools.process.factory.DescribeParameter;
import org.geotools.process.factory.DescribeProcess;
import org.geotools.process.factory.DescribeResult;

/**
 * Process for creating a new GeoPackage file.
 */
@DescribeProcess(title = "Create GeoPackage", description = "Process for creating GeoPackage file.")
public class GeoPackageProcess implements NivaProcess {
	
	
	@DescribeResult(name = "result", description = "GeoPackage file created.")
	public String execute(@DescribeParameter(name="path", description="Relative or absolute path to new GeoPackage") String path) throws ProcessException {
		GeoServerResourceLoader loader = GeoServerExtensions.bean(GeoServerResourceLoader.class);
		if (loader == null) {
			throw new RuntimeException("GeoServerResourceLoader not found");
		}
		try {
			File gpkgFile = loader.createFile(path);
			try (GeoPackage geopkg = new GeoPackage(gpkgFile)) {
				geopkg.init(); // Initialize the GeoPackage file
			}
			
			return gpkgFile.getAbsolutePath();
		} catch (IOException e) {
			throw new ProcessException("Error creating GeoPackage file at: " + path + ". Message: " + e.getMessage(), e);
		}
	}

}
