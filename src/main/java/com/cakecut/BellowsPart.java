package com.cakecut;

/**
 * 风箱标记接口：普通风箱和接入机械动力后的动力学风箱都实现它，
 * 这样古代窑炉成型检测不需要直接引用机械动力的类，没装机械动力时也能正常加载。
 */
public interface BellowsPart {
}