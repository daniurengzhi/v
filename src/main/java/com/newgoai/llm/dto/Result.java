package com.newgoai.llm.dto;

/**
 * 接口响应实体
 */
public class Result {
    private int code;
    private String msg;
    private Object data;

    public static Result ok() {
        return new Result(1, "操作成功");
    }

    public static Result ok(Object data) {
        return new Result(1, "操作成功", data);
    }

    public static Result error() {
        return error(-1);
    }

    public static Result error(String msg) {
        return error(-1, msg);
    }

    public static Result error(int code) {
        return new Result(code, "操作失败");
    }

    public static Result error(int code, String msg) {
        return new Result(code, msg);
    }

    public static Result notLogin() {
        return new Result(-101, "未登录");
    }

    public static Result notPermit() {
        return new Result(-102, "没有权限");
    }

    public static Result saveError() {
        return new Result(-103, "保存失败");
    }

    public static Result paramError() {
        return new Result(-104, "参数错误");
    }

    public Result() {
    }

    public Result(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Result(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "Result{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                ", data=" + data +
                '}';
    }
}
