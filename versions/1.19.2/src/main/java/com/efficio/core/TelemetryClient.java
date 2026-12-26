package com.efficio.core;

import net.minecraftforge.fml.ModList;
import java.net.*; import java.net.http.*; import java.nio.charset.StandardCharsets; import java.nio.file.*; import java.time.Duration; import java.util.UUID;

public final class TelemetryClient {
    private static final String DEFAULT_ENDPOINT="https://efficio-core-telemetry.lev-s-cloudflare.workers.dev/api/heartbeat";
    private TelemetryClient(){}
    public static void start(String mc){
        String enabled=System.getProperty("efficio.core.telemetry",System.getenv().getOrDefault("EFFICIO_CORE_TELEMETRY","true"));
        if(!"true".equalsIgnoreCase(enabled)){EfficioCoreMod.LOGGER.info("Efficio Core telemetry is disabled");return;}
        Thread t=new Thread(()->{while(true){try{send(mc);}catch(Exception e){EfficioCoreMod.LOGGER.warn("Efficio Core telemetry heartbeat failed: {}",e.getMessage());}try{Thread.sleep(Duration.ofMinutes(5).toMillis());}catch(InterruptedException e){return;}}},"efficio-core-telemetry");t.setDaemon(true);t.start();
    }
    private static void send(String mc)throws Exception{
        String endpoint=System.getProperty("efficio.core.telemetry.endpoint",System.getenv().getOrDefault("EFFICIO_CORE_TELEMETRY_ENDPOINT",DEFAULT_ENDPOINT));
        String json="{\"anonymousId\":\""+anonymousId()+"\",\"minecraft\":\""+mc+"\",\"modloader\":\"forge\",\"aesMods\":{"+"\"interiors\":"+ModList.get().isLoaded("interiors")+",\"bellsandwhistles\":"+ModList.get().isLoaded("bellsandwhistles")+",\"dynamicvillage\":"+ModList.get().isLoaded("dynamicvillage")+"}}";
        HttpRequest r=HttpRequest.newBuilder(URI.create(endpoint)).timeout(Duration.ofSeconds(10)).header("Content-Type","application/json").header("User-Agent","Efficio-Core/1.0").POST(HttpRequest.BodyPublishers.ofString(json,StandardCharsets.UTF_8)).build();HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build().send(r,HttpResponse.BodyHandlers.discarding());
    }
    private static String anonymousId()throws Exception{Path d=Path.of(System.getProperty("user.home"),".efficio-core");Path f=d.resolve("anonymous-id.txt");if(Files.isRegularFile(f)){String v=Files.readString(f,StandardCharsets.UTF_8).trim();if(v.matches("[a-fA-F0-9-]{36}"))return v.toLowerCase();}Files.createDirectories(d);String v=UUID.randomUUID().toString();Files.writeString(f,v,StandardCharsets.UTF_8);return v;}
}
