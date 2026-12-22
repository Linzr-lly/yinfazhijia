package com.xhzb.nursing.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.ai.chat.messages.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class Msg {
    MessageType messageType;
    String text;
    Map<String, Object> metadata;
    private LocalDateTime createTime;


    //该方法是把message类转化成msg类，将接口变成一个类
    public Msg(Message message) {
        this.messageType = message.getMessageType();
        this.text = message.getText();
        this.metadata = message.getMetadata();
        createTime = LocalDateTime.now();
    }


    /*
    * toMessage方法:  将这个msg类转化成message这个接口的一个实现类
    *   该方法才能在是为了解决springAi的默认message类是无法对数据进行序列化的，这个message类是一个接口，此方法是创建该接口的实现类
    *
    * */
    public Message toMessage() {
        return switch (messageType) {
            case SYSTEM -> new SystemMessage(text);
            case USER -> UserMessage.builder().text(text).media(List.of()).metadata(metadata).build();
            case ASSISTANT -> AssistantMessage.builder().content(text).properties(metadata).media(List.of()).build();
            default -> throw new IllegalArgumentException("Unsupported message type: " + messageType);
        };
    }
}