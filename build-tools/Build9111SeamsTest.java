import org.junit.Test; import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.res.textures.*;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import java.io.File; import java.nio.file.Files; import java.util.*;
public class Build9111SeamsTest {
 @Test public void latchGate(){ long cap=805306368L; assertFalse(TextureDiskCacheEvictor.emergencyPass3Applies(812692250L,cap,false)); assertTrue(TextureDiskCacheEvictor.emergencyPass3Applies(812692250L,cap,true)); assertFalse(TextureDiskCacheEvictor.emergencyPass3Applies(cap,cap,true)); assertEquals((long)(cap*0.90),TextureDiskCacheEvictor.emergencyTargetBytes(cap+1,cap)); /* 9.113 desk A intentional */ }
 @Test public void derivedAndCap(){ assertFalse(TextureCache.shouldWriteDerived(true)); assertTrue(TextureCache.shouldWriteDerived(false)); assertEquals(16,TextureCompressedCache.effectiveDownloadCap(128,0,true)) /* 9.120 intentional: latched squeeze 8->16 */; assertEquals(32,TextureCompressedCache /* 9.119 intentional: concurrency ceiling */.effectiveDownloadCap(128,0,false)); }
 @Test public void gltfTtl(){ assertEquals(60000L,GLTFMaterialStore.failedTtlMs(0)); assertTrue(GLTFMaterialStore.failedReaskDue(1000,0,61000)); assertFalse(GLTFMaterialStore.failedReaskDue(1000,0,60000)); }
 @Test public void latchedEvictDeletes() throws Exception { File dir=Files.createTempDirectory("ev9111").toFile(); long now=System.currentTimeMillis(); for(int i=0;i<10;i++){File f=new File(dir,"00000000-0000-0000-0000-00000000000"+i+".jp2"); Files.write(f.toPath(),new byte[1000]); f.setLastModified(now-180000);} TextureDiskCacheEvictor.Result r=TextureDiskCacheEvictor.evictIfNeeded(Arrays.asList(dir),9000,now,900000,true); assertTrue(r.pass3Deleted>0); assertTrue(r.bytesAfter<=9000); }
 @Test public void classify(){ assertEquals(0,TextureDiskCacheEvictor.classifyDeleteResult(true,false)); assertEquals(1,TextureDiskCacheEvictor.classifyDeleteResult(false,false)); assertEquals(2,TextureDiskCacheEvictor.classifyDeleteResult(false,true)); }
}
