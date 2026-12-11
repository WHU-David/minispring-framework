package edu.course.demo.library.legacy;

/**
 * 不可修改的第三方短信客户端模拟；保持类声明和 public 方法签名不变。
 */
public final class LegacySmsClient {

    /** 模拟发送；真实网关才会访问网络。 */
    public boolean pushText(String phone, String text) {
        return true;
    }
}
