/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon;

import com.watabou.utils.GameSettings;

/** MOD 菜单的所有开关都走游戏自带的偏好设置，跨局保留，不写存档。 */
public class MODSettings {

	private static final String KEY_HP       = "mod_hp_multiplier";
	private static final String KEY_REGEN    = "mod_regen_speed";
	private static final String KEY_MOVE     = "mod_move_speed";
	private static final String KEY_ATTACK   = "mod_attack_speed";
	private static final String KEY_CONTINUE= "mod_continue_button";

	// 1x ~ 5x
	public static int hpMultiplier(){
		return GameSettings.getInt(KEY_HP, 1, 1, 5);
	}
	public static void hpMultiplier(int value){
		GameSettings.put(KEY_HP, value);
	}

	// 0 = 关闭，1x ~ 5x
	public static int regenSpeed(){
		return GameSettings.getInt(KEY_REGEN, 1, 0, 5);
	}
	public static void regenSpeed(int value){
		GameSettings.put(KEY_REGEN, value);
	}

	// 1x ~ 5x
	public static int moveSpeed(){
		return GameSettings.getInt(KEY_MOVE, 1, 1, 5);
	}
	public static void moveSpeed(int value){
		GameSettings.put(KEY_MOVE, value);
	}

	// 1x ~ 5x
	public static int attackSpeed(){
		return GameSettings.getInt(KEY_ATTACK, 1, 1, 5);
	}
	public static void attackSpeed(int value){
		GameSettings.put(KEY_ATTACK, value);
	}

	// 失败画面是否多一个「继续」按钮
	public static boolean continueButton(){
		return GameSettings.getBoolean(KEY_CONTINUE, false);
	}
	public static void continueButton(boolean value){
		GameSettings.put(KEY_CONTINUE, value);
	}
}
