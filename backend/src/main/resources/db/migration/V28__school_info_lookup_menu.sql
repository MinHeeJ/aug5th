-- Add R09-only NEIS school information lookup menu without storing external rows.
INSERT INTO menus (menu_id, parent_menu_id, menu_name, screen_id, url, display_order)
VALUES ('M-EXTERNAL-INTEGRATIONS', 'M-SYSTEM', '외부 연동', 'ROOT-INTEGRATIONS', '/admin/integrations', 35)
ON CONFLICT (menu_id) DO UPDATE SET
    parent_menu_id = EXCLUDED.parent_menu_id,
    menu_name = EXCLUDED.menu_name,
    screen_id = EXCLUDED.screen_id,
    url = EXCLUDED.url,
    display_order = EXCLUDED.display_order;

INSERT INTO menus (menu_id, parent_menu_id, menu_name, screen_id, url, display_order)
VALUES ('M-SCHOOL-INFO', 'M-EXTERNAL-INTEGRATIONS', '학교정보 조회', 'SCR-SCHOOL-INFO', '/admin/integrations/school-info', 36)
ON CONFLICT (menu_id) DO UPDATE SET
    parent_menu_id = EXCLUDED.parent_menu_id,
    menu_name = EXCLUDED.menu_name,
    screen_id = EXCLUDED.screen_id,
    url = EXCLUDED.url,
    display_order = EXCLUDED.display_order;

INSERT INTO menu_permissions (target_type, target_id, menu_id, allowed)
VALUES ('ROLE', 'R09', 'M-EXTERNAL-INTEGRATIONS', true)
ON CONFLICT DO NOTHING;

INSERT INTO menu_permissions (target_type, target_id, menu_id, allowed)
VALUES ('ROLE', 'R09', 'M-SCHOOL-INFO', true)
ON CONFLICT DO NOTHING;

INSERT INTO function_permissions (role_code, screen_id, action_code, allowed)
VALUES ('R09', 'SCR-SCHOOL-INFO', 'READ', true)
ON CONFLICT DO NOTHING;
