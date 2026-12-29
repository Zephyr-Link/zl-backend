package com.zl.common.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

 /**
 * 统一返回结果
 * @param <T>
 * @Auther GuihaoLv
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Result<T>  implements Serializable{

    private static final long serialVersionUID = 1L;

    private Integer code; //状态码
    private String message; //消息
    private T data; //响应数据
    private String traceId; //链路追踪ID
    private long timestamp; //响应时间戳（毫秒）

    /**
     * 无响应数据的成功响应
     * @return
     * @param <T>
     */
    public static<T> Result<T> success(){
        Result<T> result=new Result<>();
        result.setCode(200);
        fillTrace(result);
        return result;
    }

    /**
     * 带响应数据的成功响应
     * @param data
     * @return
     * @param <T>
     */
    public static <T>Result<T> success(T data){
        Result<T> result=new Result<>();
        result.setCode(200);
        result.setData(data);
        fillTrace(result);
        return result;
    }


    /**
     * 响应失败
     * @param message
     * @return
     * @param <T>
     */
    public static <T> Result<T> fail(String message){
        Result<T> result=new Result<>();
        result.setCode(500);
        result.setMessage(message);
        fillTrace(result);
        return result;
    }

    /**
     * 响应失败（带错误码）
     * @param code 错误码
     * @param message 错误消息
     * @return
     * @param <T>
     */
    public static <T> Result<T> fail(Integer code, String message){
        Result<T> result=new Result<>();
        result.setCode(code);
        result.setMessage(message);
        fillTrace(result);
        return result;
    }

    /**
     * 响应失败（带错误码和数据）
     * @param code 错误码
     * @param message 错误消息
     * @param data 响应数据
     * @return
     * @param <T>
     */
    public static <T> Result<T> fail(Integer code, String message, T data){
        Result<T> result=new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(data);
        fillTrace(result);
        return result;
    }

    /**
     * 填充时间戳；traceId 由 web 层的 ResponseBodyAdvice 从 MDC 回写（避免 zl-core 依赖 slf4j）
     */
    private static void fillTrace(Result<?> result) {
        result.setTimestamp(System.currentTimeMillis());
    }

}