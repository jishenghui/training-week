// 简单的消息提示工具类
class Message {
  constructor() {
    // 消息容器
    this.container = null;
  }

  // 创建消息容器
  _createContainer() {
    if (!this.container) {
      this.container = document.createElement('div');
      this.container.className = 'message-container';
      this.container.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        z-index: 9999;
        display: flex;
        flex-direction: column;
        gap: 10px;
      `;
      document.body.appendChild(this.container);
    }
    return this.container;
  }

  // 创建消息元素
  _createMessageElement(content, type = 'info') {
    const message = document.createElement('div');
    message.className = `message message-${type}`;
    
    // 设置不同类型消息的样式
    let bgColor;
    switch (type) {
      case 'success':
        bgColor = '#52c41a';
        break;
      case 'error':
        bgColor = '#f5222d';
        break;
      case 'warning':
        bgColor = '#faad14';
        break;
      case 'info':
      default:
        bgColor = '#1890ff';
    }

    message.style.cssText = `
      padding: 12px 16px;
      background-color: ${bgColor};
      color: white;
      border-radius: 4px;
      box-shadow: 0 2px 8px rgba(0,0,0,0.15);
      max-width: 300px;
      word-wrap: break-word;
      animation: messageSlideIn 0.3s ease-out;
      opacity: 0;
      transform: translateX(100%);
    `;

    message.textContent = content;
    
    // 添加动画
    setTimeout(() => {
      message.style.opacity = '1';
      message.style.transform = 'translateX(0)';
    }, 10);

    // 创建动画样式
    if (!document.getElementById('message-animation')) {
      const style = document.createElement('style');
      style.id = 'message-animation';
      style.textContent = `
        @keyframes messageSlideIn {
          from {
            opacity: 0;
            transform: translateX(100%);
          }
          to {
            opacity: 1;
            transform: translateX(0);
          }
        }
        @keyframes messageSlideOut {
          from {
            opacity: 1;
            transform: translateX(0);
          }
          to {
            opacity: 0;
            transform: translateX(100%);
          }
        }
      `;
      document.head.appendChild(style);
    }

    return message;
  }

  // 显示消息
  show(content, type = 'info', duration = 3000) {
    if (typeof window === 'undefined') return;

    const container = this._createContainer();
    const message = this._createMessageElement(content, type);
    
    container.appendChild(message);

    // 自动关闭
    setTimeout(() => {
      message.style.animation = 'messageSlideOut 0.3s ease-in';
      message.style.opacity = '0';
      message.style.transform = 'translateX(100%)';
      
      setTimeout(() => {
        if (message.parentNode) {
          message.parentNode.removeChild(message);
        }
        // 如果没有消息了，移除容器
        if (container.children.length === 0 && container.parentNode) {
          container.parentNode.removeChild(container);
          this.container = null;
        }
      }, 300);
    }, duration);

    return message;
  }

  // 成功消息
  success(content, duration = 3000) {
    return this.show(content, 'success', duration);
  }

  // 错误消息
  error(content, duration = 3000) {
    return this.show(content, 'error', duration);
  }

  // 警告消息
  warning(content, duration = 3000) {
    return this.show(content, 'warning', duration);
  }

  // 信息消息
  info(content, duration = 3000) {
    return this.show(content, 'info', duration);
  }
}

// 导出单例实例
const message = new Message();
export default message;