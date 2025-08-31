
package com.example.xiaobaidemo.dto;

import java.util.List;

// 使用泛型 <T> 使其可以用于任何类型的内容
//绝对没有撤销操作好吧?算了都提交了吧
public class PageDTO<T> {

    private List<T> content; // 当前页的数据
    private int totalPages; // 总页数
    private int number;     // 当前页码 (从0开始)
    private boolean first;  // 是否是第一页
    private boolean last;   // 是否是最后一页

    // Jackson 反序列化需要一个无参构造函数
    public PageDTO() {
    }

    // 省略下面的 getter 和 setter 方法...

    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public boolean isFirst() {
        return first;
    }

    public void setFirst(boolean first) {
        this.first = first;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }
}