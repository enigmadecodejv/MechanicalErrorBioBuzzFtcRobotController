package org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS;

import com.qualcomm.robotcore.hardware.Gamepad;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.Map;


/*Get back to make a decision on this later*/
public class GamepadManager {
    public static class GameAction{
        private Gamepad gamepad;
        private Field field;
        public GameAction(Gamepad gamepad, Field field){
            this.gamepad = gamepad;
            this.field = field;
        }
        public GameAction(Field field, Gamepad gamepad){
            this.gamepad = gamepad;
            this.field = field;
        }
        public Gamepad getGamepad(){
            return gamepad;
        }
        public Field getField(){
            return field;
        }
    }
    public static String[] doubleActions = {"drive", "strafe", "turn"};
    public static String[] booleanActions = {};
    private static String[] actions;
    public static Map<String, GameAction> gameActions;
    public static Gamepad gamepad1;
    public static Gamepad gamepad2;

    //public static void startGamepadManager/*set keybinds*/(Gamepad gamepad1, Gamepad gamepad2, String[] newDoubleActions, String[] newBooleanActions) throws Exception{
        /*GamepadManager.gamepad1 = gamepad1;
        GamepadManager.gamepad2 = gamepad2;
        if(newDoubleActions != null && newDoubleActions.length != 0){
            String[] doublActions = doubleActions;
            doubleActions = new String[doublActions.length + newDoubleActions.length];
            System.arraycopy(doublActions, 0, doubleActions, 0, doublActions.length);
            System.arraycopy(newDoubleActions, 0, doubleActions, doublActions.length, newDoubleActions.length);
        }
        if(newBooleanActions != null && newBooleanActions.length != 0){
            String[] boolActions = booleanActions;
            booleanActions = new String[boolActions.length + newBooleanActions.length];
            System.arraycopy(boolActions, 0, booleanActions, 0, boolActions.length);
            System.arraycopy(newBooleanActions, 0, booleanActions, boolActions.length, newBooleanActions.length);
        }
        actions = new String[doubleActions.length + booleanActions.length];
        if(doubleActions.length != 0) {
            for (int i = 0; i < doubleActions.length; i++) {
                actions[i] = doubleActions[i];
            }
        }
        if(booleanActions.length != 0){
            for(int i = 0; i < booleanActions.length; i++){
                actions[i + doubleActions.length] = booleanActions[i];
            }
        }
        gameActions = new HashMap<String, GameAction>((int) Math.ceil(actions.length/0.75));
        for(String name:actions){
            Gamepad gamepad;
            String[] strings = ConfigManager.config.get(name).split("\\.");
            if (strings.length != 2){
                throw new Exception("Please put a single dot in your button configurations. You currently have " + strings.length + "dots in your config.");
            }
            if(strings[0].equals("gamepad1")){
                gamepad = gamepad1;
            }else if(strings[0].equals("gamepad2")){
                gamepad = gamepad2;
            }else{
                throw new Exception("Please put a valid gamepad in your button configuration files.");
            }
            try {
                gameActions.put(name, new GameAction(gamepad, gamepad.getClass().getDeclaredField(strings[1])));
            }catch(NoSuchFieldException e){
                throw new Exception("Please put a valid button in your button configuration files.");
            }
        }
    }
    public static void startGamepadManager(Gamepad gamepad1, Gamepad gamepad2) throws Exception{
        startGamepadManager(gamepad1, gamepad2, null, null);
    }*/

    public static void startGamepadManager(Gamepad gamepad1, Gamepad gamepad2){
        GamepadManager.gamepad1 = gamepad1;
        GamepadManager.gamepad2 = gamepad2;
    }

    /*public static double getOutDouble(String name) throws IllegalArgumentException, IllegalAccessException{
        GameAction action = gameActions.get(name);
        return action.getField().getDouble(action.getGamepad());
    }*/
    /*public static boolean getOutBool(String name) throws IllegalArgumentException, IllegalAccessException{
        GameAction action = gameActions.get(name);
        return action.getField().getBoolean(action.getGamepad());
    }*/
    private static Member getFieldOrMethod(String button) throws NoSuchMethodException, NoSuchFieldException{
        if(button.contains("()")){
            String method = button.replace("()", "");
            return Gamepad.class.getMethod(method);
        }else{
            return Gamepad.class.getField(button);
        }
    }
    public static double getOutDouble(String name) throws NoSuchMethodException, IllegalAccessException, InvocationTargetException, ClassCastException, NoSuchFieldException {
        String raw = ConfigManager.config.get(name);
        if(raw == null){
            throw new NullPointerException("Please add " + name + " to the config with a corresponding gamepad method or field");
        }
        String[] parts = raw.split("\\.");
        Gamepad gamepad;
        if(parts[0].equals("gamepad1")){
            gamepad = gamepad1;
        }else if(parts[0].equals("gamepad2")){
            gamepad = gamepad2;
        }else{
            throw new NullPointerException("Make sure to format your config correctly. The gamepad configuration with name " + name + " doesn't have a working gamepad in it. Gamepad inputs should be formatted as gamepad.field or method (e.g. gamepad1.a or gamepad2.bWasPressed())");
        }
        String button = parts[1];
        Member value;
        try {
            value = getFieldOrMethod(button);
        }catch(NoSuchMethodException e){
            throw new NoSuchMethodException("Make sure to input a real gamepad method name into the config for " + name + " the actual exception message is " + e.getMessage());
        }catch(NoSuchFieldException e){
            throw new NoSuchFieldException("Make sure to input a real gamepad field name into the config for " + name + " the actual exception message is " + e.getMessage());
        }
        if(button.contains("()")){
            Method method = (Method) value;
            if(method.getReturnType().getName().equals("float") || method.getReturnType().getName().equals("double")) {
                return (double) method.invoke(gamepad);
            }else{
                throw new ClassCastException("Please put a gamepad method that returns a double into the config for " + name);
            }
        }else{
            Field field = (Field) value;
            if(field.getType().getName().equals("float") || field.getType().getName().equals("double")) {
                return field.getDouble(gamepad);
            }else{
                throw new ClassCastException("Please put a gamepad field that returns a double into the config for " + name);
            }
        }
    }
    public static boolean getOutBool(String name, double[] range) throws NoSuchMethodException, IllegalAccessException, InvocationTargetException, ClassCastException, NoSuchFieldException{
        String raw = ConfigManager.config.get(name);
        if(raw == null){
            throw new NullPointerException("Please add " + name + " to the config with a corresponding gamepad method or field");
        }
        String[] parts = raw.split("\\.");
        Gamepad gamepad;
        if(parts[0].equals("gamepad1")){
            gamepad = gamepad1;
        }else if(parts[0].equals("gamepad2")){
            gamepad = gamepad2;
        }else{
            throw new NullPointerException("Make sure to format your config correctly. The gamepad configuration with name " + name + "doesn't have a working gamepad in it. Gamepad inputs should be formatted as gamepad.field or method (e.g. gamepad1.a or gamepad2.bWasPressed())");
        }
        String button = parts[1];
        Member value;
        try {
            value = getFieldOrMethod(button);
        }catch(NoSuchMethodException e){
            throw new NoSuchMethodException("Make sure to input a real gamepad method name into the config for " + name + " the actual exception message is " + e.getMessage());
        }catch(NoSuchFieldException e){
            throw new NoSuchFieldException("Make sure to input a real gamepad field name into the config for " + name + " the actual exception message is " + e.getMessage());
        }
        if(button.contains("()")){
            Method method = (Method) value;
            if(method.getReturnType().getName().equals("boolean")) {
                return (boolean) method.invoke(gamepad);
            }else if(method.getReturnType().getName().equals("double") || method.getReturnType().getName().equals("float")){
                double invocation = (double) method.invoke(gamepad);
                return invocation > range[0] && invocation < range[1];
            }else{
                throw new ClassCastException("Please put a gamepad method that returns a boolean or a double into the config for " + name);
            }
        }else{
            Field field = (Field) value;
            if(field.getType().getName().equals("boolean")) {
                return field.getBoolean(gamepad);
            }else if(field.getType().getName().equals("double") || field.getType().getName().equals("float")){
                double invocation = field.getDouble(gamepad);
                return invocation >= range[0] && invocation <= range[1];
            }else{
                throw new ClassCastException("Please put a gamepad field that returns a boolean or a double into the config for " + name);
            }
        }
    }
    public static boolean getOutBool(String name) throws NoSuchMethodException, IllegalAccessException, InvocationTargetException, ClassCastException, NoSuchFieldException{
        String raw = ConfigManager.config.get(name + "Range");
        if(raw == null){
            try {
                return getOutBool(name, null);
            }catch(NullPointerException e){
                throw new NullPointerException("Please make sure to put a range for " + name + " in the config. The format should be " + name + "Range: [your intended range]");
            }
        }
        String[] rangeString = raw.split(",");
        return getOutBool(name, new double[]{Double.parseDouble(rangeString[0]), Double.parseDouble(rangeString[1])});
    }
}
