package net.minecraftforge.event;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface ForgeSubscribe { boolean receiveCanceled() default false; }
