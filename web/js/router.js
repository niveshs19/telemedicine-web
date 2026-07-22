// Custom Hash-based Single Page Application Router

export const getRouteFromHash = () => {
    const hash = window.location.hash || '#/splash';
    const path = hash.substring(2) || 'splash';
    const parts = path.split('/');
    return {
        name: parts[0],
        params: parts.slice(1)
    };
};

export const navigateToHash = (name, params = []) => {
    const paramStr = params.length > 0 ? '/' + params.join('/') : '';
    window.location.hash = `#/${name}${paramStr}`;
};
