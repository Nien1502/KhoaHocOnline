//Toast message
function toast({
    title = 'Success',
    message = 'Tạo tài khoản thành công',
    type = 'success', 
    duration = 3000
}){
    const main = document.getElementById('toast');
    if(main){
        const toast = document.createElement('div');
        //Auto remove toast
        const autoRemove = setTimeout(function(){
            main.removeChild(toast);
        },duration+1000);
        //Remove toast when click btn close
        toast.onclick = function(e){
            if(e.target.closest('.fa-solid')){
                main.removeChild(toast);
                clearTimeout(autoRemove);
            }
        }
        const colors = {
            success: '#16a34a',
            info:    '#0284c7',
            warning: '#d97706',
            error:   '#dc2626'
        };
        const icons = {
            success: 'fa-solid fa-circle-check',
            info:    'fa-solid fa-circle-info',
            warning: 'fa-solid fa-triangle-exclamation',
            error:   'fa-solid fa-circle-exclamation'
        };
        const color = colors[type] || colors.info;
        const icon  = icons[type]  || icons.info;
        const delay = (duration / 1000).toFixed(2);
        toast.classList.add('toast', `toast--${type}`);
        toast.style.animation = `slideInLeft ease 0.3s, fadeOut ease 0.4s ${delay}s forwards`;
        toast.innerHTML = `
    <div class="toast__private">
        <div class="toast__icon"><i class="${icon}"></i></div>
        <div class="toast__body">
            <h3 class="toast__title">${title}</h3>
            <p class="toast__msg">${message}</p>
        </div>
        <div class="toast__close"><i class="fa-solid fa-xmark"></i></div>
    </div>
    <div class="toast__background" style="background-color:${color};animation:background_time ${delay}s linear forwards;"></div>`;
    main.appendChild(toast);
    }
}