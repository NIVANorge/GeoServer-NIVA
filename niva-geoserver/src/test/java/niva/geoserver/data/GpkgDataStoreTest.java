package niva.geoserver.data;

import java.util.Map;
import java.util.HashMap;
import java.io.InputStream;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.nio.file.StandardCopyOption;
import java.nio.file.Files;

import org.geoserver.catalog.Catalog;
import org.geoserver.catalog.StoreInfo;
import org.geoserver.catalog.impl.DataStoreInfoImpl;
import org.geotools.TestData;
import org.geotools.api.data.DataStore;
import org.geotools.api.data.DataStoreFinder;
import org.junit.Assert;
import org.junit.Test;


/**
 * Test for GeoPackage DataStore within the NIVA GeoServer context.
 * This test verifies that a GeoPackage data store can be created and accessed correctly.
 */
public class GpkgDataStoreTest extends NivaTestSupport {

	@Test
	public void testLocalGpkgDataStore() throws IOException {
		File root = testData.getDataDirectoryRoot();
		File targetFile = new File(root, "data/Intern_cache.gpkg");
		
		try (InputStream in = TestData.openStream(this, "Intern_cache.gpkg")) {
			Files.copy(in,  targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
		}
		
		Map<String, Serializable> params = new HashMap<>();
		params.put("dbtype", "geopkg");
		params.put("database", targetFile.getAbsolutePath());
		params.put("read-only",  "false");
		
		DataStore store = DataStoreFinder.getDataStore(params);
		Assert.assertNotNull(store);
		
		try {
			String[] names = store.getTypeNames();
			Assert.assertEquals(0, names.length);
		} finally {
			store.dispose();
		}
	}
	
	
	@Test
	public void testDataCatalogGpkgDataStore() throws Exception {
		File root = testData.getDataDirectoryRoot();
		File targetFile = new File(root, "data/Intern_cache.gpkg");
		
		try (InputStream in = TestData.openStream(this, "Intern_cache.gpkg")) {
			Files.copy(in,  targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
		}
		
		Catalog catalog = getCatalog();
		
		StoreInfo store = new DataStoreInfoImpl(catalog);
		store.setName("Intern_cache");
		store.setWorkspace(catalog.getWorkspaceByName("no.niva.aquamonitor"));
		
		Map<String, Serializable> params = store.getConnectionParameters();
		params.put("namespace", "http://www.aquamonitor.no/");
		params.put("dbtype", "geopkg");
		params.put("database", "file:data/Intern_cache.gpkg");
		params.put("read-only", Boolean.FALSE);
		
		catalog.add(store);
		try {
			Assert.assertNotNull(catalog.getDataStoreByName("no.niva.aquamonitor", "Intern_cache"));
			DataStore dataStore = (DataStore)catalog.getDataStoreByName("no.niva.aquamonitor", "Intern_cache").getDataStore(null);
			String[] names  = dataStore.getTypeNames();
			Assert.assertEquals(0, names.length);
		} finally {
			catalog.remove(store);
			targetFile.delete();
		}
	}
	
	@Test
	public void testCacheGpkgDataStore() throws Exception {
		File root = testData.getDataDirectoryRoot();
		File targetFile = new File(root, "data/Intern_cache.gpkg");
		
		try (InputStream in = TestData.openStream(this, "Intern_cache.gpkg")) {
			Files.copy(in,  targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
		}
		
		Catalog catalog = getCatalog();
		
		StoreInfo store = new DataStoreInfoImpl(catalog);
		store.setName("Intern_cache");
		store.setWorkspace(catalog.getWorkspaceByName("no.niva.aquamonitor"));
		
		Map<String, Serializable> params = store.getConnectionParameters();
		params.put("namespace", "http://www.aquamonitor.no/");
		params.put("dbtype", "cache");
		params.put("backend", "dbtype=aquamonitor-site;host=https://test-aquamonitor.niva.no/;site=Intern");
		params.put("cache", "dbtype=geopkg;database=data/Intern_cache.gpkg;read-only=false");
		params.put("update", 60);
		params.put("cache-name",  "%s");
		
		catalog.add(store);
		try {
			Assert.assertNotNull(catalog.getDataStoreByName("no.niva.aquamonitor", "Intern_cache"));
			DataStore dataStore = (DataStore)catalog.getDataStoreByName("no.niva.aquamonitor", "Intern_cache").getDataStore(null);
			String[] names  = dataStore.getTypeNames();
			Assert.assertEquals(2, names.length);
		} finally {
			catalog.remove(store);
			targetFile.delete();
		}
	}
}
