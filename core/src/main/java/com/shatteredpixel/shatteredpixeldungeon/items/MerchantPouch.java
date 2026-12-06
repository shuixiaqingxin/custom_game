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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

/**
 * 便携售货袋：使用后直接打开商店同款的「出售」界面，
 * 可以在任何楼层、任何时候把背包里用不上的东西换成金币。
 *
 * 本道具不消耗、不花费回合，售价与可出售条件完全复用 Shopkeeper 的逻辑，
 * 因此不会比站在商店里卖更赚，也不会破坏原有的物品过滤规则。
 */
public class MerchantPouch extends Item {

	private static final String AC_SELL = "SELL";

	{
		image = ItemSpriteSheet.MERCHANT_POUCH;

		// 一局只存在一个，复活时也会保留
		unique = true;

		// 不设 value()，保持 0：Shopkeeper.canSell 会把它排除在可出售列表之外，
		// 避免玩家把袋子自己卖掉、从此失去这个功能
		defaultAction = AC_SELL;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_SELL );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if ( action.equals( AC_SELL ) ) {
			curUser = hero;
			curItem = this;

			// 复用商店的出售界面：选择物品 -> 价格确认 -> 结算，
			// 卖完会自动回到选择界面，可以连续处理多件物品。
			// 当前楼层没有商店时，只是不产生回购记录，其余逻辑一致。
			Shopkeeper.sell();
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}
}
