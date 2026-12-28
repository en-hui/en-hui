package com.enhui.netty.rpc.framework.proxy;

import com.enhui.netty.rpc.RpcApplication;
import com.enhui.netty.rpc.framework.model.RpcRequestContent;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.CompletableFuture;

public class JdkProxy {

  /**
   * 动态代理实现
   *
   * @param clazz
   * @param <T>
   * @return
   */
  public static <T> T proxyGet(Class<T> clazz) {
    Class<?>[] methodInfo = {clazz};
    return (T)
        Proxy.newProxyInstance(
            clazz.getClassLoader(),
            methodInfo,
            new InvocationHandler() {
              @Override
              public Object invoke(Object proxy, Method method, Object[] args) {
                try {
                  RpcRequestContent content =
                      new RpcRequestContent(
                          clazz.getName(), method.getName(), method.getParameterTypes(), args);

                  CompletableFuture<Object> cf =
                      ClientFactory.transport(content, RpcApplication.protocol);
                  return cf.get();
                } catch (Exception e) {
                  System.out.println("proxy error:");
                  e.printStackTrace();
                }
                return null;
              }
            });
  }
}
