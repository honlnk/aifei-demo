package com.example.inventory;

import cn.aifei.config.AifeiConfig;
import cn.aifei.config.Plugins;
import cn.aifei.config.Routes;
import cn.aifei.config.Settings;
import cn.aifei.db.core.AifeiDbPlugin;
import cn.aifei.db.dialect.H2Dialect;
import cn.aifei.db.ext.HikariCpSupplier;
import cn.aifei.server.undertow.UndertowServer;
import com.example.inventory.store.InventoryStore;
import com.example.inventory.web.ConsoleLogFactory;
import com.example.inventory.web.HttpDispatcher;
import com.example.inventory.web.HttpHandler;
import com.example.inventory.web.HttpInput;
import com.example.inventory.web.HttpOutput;

public class InventoryConfig implements AifeiConfig<HttpInput, HttpOutput> {

    @Override
    public void config(Settings<HttpInput, HttpOutput> settings) {
        settings.setLogFactory(new ConsoleLogFactory());
        UndertowServer server = new UndertowServer().config(config -> {
            config.setHost("0.0.0.0");
            config.setPort(8080);
            config.setPrintServerUrls(true);
        });
        settings.setServer(server, new HttpDispatcher());
        settings.addHandler(new HttpHandler());
    }

    @Override
    public void config(Routes routes) {
        routes.scan("com.example.inventory.service");
    }

    @Override
    public void config(Plugins plugins) {
        HikariCpSupplier dataSource = new HikariCpSupplier(
                "jdbc:h2:file:./data/inventory;MODE=MySQL;DATABASE_TO_UPPER=false;AUTO_SERVER=TRUE",
                "sa",
                "",
                "org.h2.Driver"
        );
        AifeiDbPlugin dbPlugin = new AifeiDbPlugin("main", dataSource);
        dbPlugin.setDialect(new H2Dialect());
        plugins.add(dbPlugin);
    }

    @Override
    public void onStart() {
        InventoryStore.initDatabase();
    }
}
