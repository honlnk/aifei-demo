package com.example.inventory.web;

import cn.aifei.log.Log;
import cn.aifei.log.LogFactory;
import java.util.function.Supplier;

public class ConsoleLogFactory implements LogFactory {

    @Override
    public Log getLog() {
        return new ConsoleLog("app");
    }

    @Override
    public Log getLog(Class<?> clazz) {
        return new ConsoleLog(clazz.getName());
    }

    @Override
    public Log getLog(String name) {
        return new ConsoleLog(name);
    }

    private static class ConsoleLog implements Log {

        private final String name;

        ConsoleLog(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public boolean isTraceEnabled() {
            return false;
        }

        @Override
        public void trace(String msg, Throwable t) {
        }

        @Override
        public void trace(String msg) {
        }

        @Override
        public void trace(String format, Object arg) {
        }

        @Override
        public void trace(String format, Object arg1, Object arg2) {
        }

        @Override
        public void trace(String format, Object... arguments) {
        }

        @Override
        public void trace(Supplier<String> messageSupplier) {
        }

        @Override
        public boolean isDebugEnabled() {
            return false;
        }

        @Override
        public void debug(String msg, Throwable t) {
        }

        @Override
        public void debug(String msg) {
        }

        @Override
        public void debug(String format, Object arg) {
        }

        @Override
        public void debug(String format, Object arg1, Object arg2) {
        }

        @Override
        public void debug(String format, Object... arguments) {
        }

        @Override
        public void debug(Supplier<String> messageSupplier) {
        }

        @Override
        public boolean isInfoEnabled() {
            return true;
        }

        @Override
        public void info(String msg, Throwable t) {
            print("INFO", msg, t);
        }

        @Override
        public void info(String msg) {
            print("INFO", msg, null);
        }

        @Override
        public void info(String format, Object arg) {
            info(format(format, arg));
        }

        @Override
        public void info(String format, Object arg1, Object arg2) {
            info(format(format, arg1, arg2));
        }

        @Override
        public void info(String format, Object... arguments) {
            info(format(format, arguments));
        }

        @Override
        public void info(Supplier<String> messageSupplier) {
            info(messageSupplier.get());
        }

        @Override
        public boolean isWarnEnabled() {
            return true;
        }

        @Override
        public void warn(String msg, Throwable t) {
            print("WARN", msg, t);
        }

        @Override
        public void warn(String msg) {
            print("WARN", msg, null);
        }

        @Override
        public void warn(String format, Object arg) {
            warn(format(format, arg));
        }

        @Override
        public void warn(String format, Object arg1, Object arg2) {
            warn(format(format, arg1, arg2));
        }

        @Override
        public void warn(String format, Object... arguments) {
            warn(format(format, arguments));
        }

        @Override
        public void warn(Supplier<String> messageSupplier) {
            warn(messageSupplier.get());
        }

        @Override
        public boolean isErrorEnabled() {
            return true;
        }

        @Override
        public void error(String msg, Throwable t) {
            print("ERROR", msg, t);
        }

        @Override
        public void error(String msg) {
            print("ERROR", msg, null);
        }

        @Override
        public void error(String format, Object arg) {
            error(format(format, arg));
        }

        @Override
        public void error(String format, Object arg1, Object arg2) {
            error(format(format, arg1, arg2));
        }

        @Override
        public void error(String format, Object... arguments) {
            error(format(format, arguments));
        }

        @Override
        public void error(Supplier<String> messageSupplier) {
            error(messageSupplier.get());
        }

        private void print(String level, String msg, Throwable t) {
            System.out.println(level + " [" + name + "] " + msg);
            if (t != null) {
                t.printStackTrace(System.out);
            }
        }

        private String format(String format, Object... args) {
            String ret = format;
            if (args != null) {
                for (Object arg : args) {
                    ret = ret.replaceFirst("\\{}", String.valueOf(arg));
                }
            }
            return ret;
        }
    }
}
